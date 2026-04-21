package com.frances.staybooking.repository;

import com.frances.staybooking.model.ListingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ListingRepository extends JpaRepository<ListingEntity, Long> {

    List<ListingEntity> findAllByHostId(Long hostId);

    // even if no matched find in booking, we still return the results in listing
    // it includs overlap and non-overlap
    /**
     *      l.id    l.name  l.address   b.listing_id   b.check_in_date   b.check_out_date    b.guest_id
     *      1       aaa     123         1              04/20/2025        04/28/2025          100
     *      2       bbb     999         null              null           null                null
     *
     *      list id 1 could not live
     *      list id 2 could live
     */
    @Query(value = """
        SELECT l.*
        FROM listings l 
        LEFT JOIN bookings b 
            ON l.id = b.listing_id
            AND b.check_in_date < :checkOut
            AND b.check_out_date > :checkIn
        WHERE ST_DWithin(CAST(l.location AS geography), CAST(ST_MakePoint(:lon, :lat) AS geography), :distance)
            AND l.guest_number >= :guestNum
            AND b.listing_id IS NULL
    """, nativeQuery = true)
    List<ListingEntity> searchListings(double lat, double lon, double distance, LocalDate checkIn, LocalDate checkOut, int guestNum);
}
