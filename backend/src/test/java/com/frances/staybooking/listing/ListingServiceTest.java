package com.frances.staybooking.listing;

import com.frances.staybooking.booking.BookingService;
import com.frances.staybooking.location.GeocodingService;
import com.frances.staybooking.model.GeoPoint;
import com.frances.staybooking.model.ListingEntity;
import com.frances.staybooking.repository.ListingRepository;
import com.frances.staybooking.storage.ImageStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ListingServiceTest {

    @Mock
    public BookingService bookingService;

    @Mock
    private GeocodingService geocodingService;

    @Mock
    private ImageStorageService imageStorageService;

    @Mock
    private ListingRepository listingRepository;

    @InjectMocks
    private ListingService listingService;

    @Test
    void createListing_success() {
        when(geocodingService.getGeoPoint(any())).thenReturn(new GeoPoint(37.7749, -122.4194));
        when(imageStorageService.upload(any())).thenReturn("https://loremflickr.com/400/300/house");

        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);

        assertDoesNotThrow(() ->
                listingService.createListing(1L, "Test House", "123 Test St",
                        "A test house", 2, List.of(mockFile))
        );

        verify(listingRepository, times(1)).save(any(ListingEntity.class));
    }

    @Test
    void createListing_invalidGuestNumber_throwsException() {
        assertThrows(InvalidListingException.class, () ->
                listingService.createListing(1L, "Test", "123 St", "Desc", 0, List.of())
        );
    }

    @Test
    void deleteListing_wrongHost_throwsException() {
        ListingEntity listing = mock(ListingEntity.class);
        when(listing.getHostId()).thenReturn(99L);
        when(listingRepository.getReferenceById(1L)).thenReturn(listing);

        assertThrows(DeleteListingNotAllowedException.class, () ->
                listingService.deleteListing(1L, 1L)
        );
    }

    @Test
    void search_invalidLatitude_throwsException() {
        assertThrows(InvalidListingSearchException.class, () ->
                listingService.search(200, 0, 1000,
                        java.time.LocalDate.now().plusDays(1),
                        java.time.LocalDate.now().plusDays(5), 2)
        );
    }
}
