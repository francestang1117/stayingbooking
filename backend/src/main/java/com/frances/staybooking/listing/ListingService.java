package com.frances.staybooking.listing;

import com.frances.staybooking.booking.BookingService;
import com.frances.staybooking.location.GeocodingService;
import com.frances.staybooking.model.*;
import com.frances.staybooking.repository.ListingRepository;
import com.frances.staybooking.storage.ImageStorageService;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@Service
public class ListingService {

    private static final GeometryFactory GEOMETRY_FACTORY = new GeometryFactory();

    private final BookingService bookingService;
    private final GeocodingService geocodingService;
    private final ImageStorageService imageStorageService;
    private final ListingRepository listingRepository;

    public ListingService(BookingService bookingService, GeocodingService geocodingService, ImageStorageService imageStorageService, ListingRepository listingRepository) {
        this.bookingService = bookingService;
        this.geocodingService = geocodingService;
        this.imageStorageService = imageStorageService;
        this.listingRepository = listingRepository;
    }

    public List<ListingDto> getListings(Long hostId) {
        return listingRepository.findAllByHostId(hostId)
                .stream()
                .map(ListingDto::new)
                .toList();
    }

    @Transactional
    public void createListing(long hostId, String name, String address, String description, int guestNumber, List<MultipartFile> images) {
        if (guestNumber <= 0) {
            throw new InvalidListingException("Guest number must be at least 1.");
        }

        List<String> uploadedUrls = images.parallelStream()
                .filter(image -> image != null && !image.isEmpty())
                .map(imageStorageService::upload)
                .toList();

        GeoPoint geoPoint = geocodingService.getGeoPoint(address);

        listingRepository.save(
                new ListingEntity(
                        null,
                        hostId,
                        name,
                        address,
                        description,
                        guestNumber,
                        uploadedUrls,
                        GEOMETRY_FACTORY.createPoint(new Coordinate(geoPoint.lon(), geoPoint.lat()))
                )
        );
    }

    @Transactional
    public void deleteListing(long hostId, long listingId) {
        ListingEntity listing = listingRepository.getReferenceById(listingId);
        if (!listing.getHostId().equals(hostId)) {
            throw new DeleteListingNotAllowedException("Host " + hostId + " not allowed to delete listing" + listingId);
        }
        if (bookingService.existsActiveBookings(listingId)) {
            throw new DeleteListingNotAllowedException("Active bookings exist, not allowed to delete listing" + listingId);
        }
        listingRepository.deleteById(listingId);
    }

    public List<ListingDto> search(double lat, double lon, int distance, LocalDate checkIn, LocalDate checkOut, int guestNum) {
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new InvalidListingSearchException("Invalid latitude or longitude");
        }
        if (distance <= 0) {
            throw new InvalidListingSearchException("Distance must be positive");
        }
        if (checkIn == null || checkOut == null) {
            throw new InvalidListingSearchException("Check-in and check-out dates are required.");
        }
        if (checkIn.isAfter(checkOut)) {
            throw new InvalidListingSearchException("Check-in date must be before check-out date");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new InvalidListingSearchException("Check-in date must be in the future");
        }
        if (guestNum <= 0) {
            throw new InvalidListingSearchException("Guest number must be at least 1.");
        }

        return listingRepository.searchListings(
                lat,
                lon,
                distance,
                checkIn,
                checkOut,
                guestNum
        )
                .stream()
                .map(ListingDto::new)
                .toList();
    }
}
