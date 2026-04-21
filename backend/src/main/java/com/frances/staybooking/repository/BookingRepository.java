package com.frances.staybooking.repository;

import com.frances.staybooking.model.BookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<BookingEntity, Long> {
    List<BookingEntity> findAllByGuestId(Long guestId);

    List<BookingEntity> findAllByListingId(Long listingId);

    @Query(value = "SELECT * FROM bookings WHERE listing_id = :listingId AND check_in_date < :checkOut AND " +
            "check_out_date > :checkIn", nativeQuery = true)
    List<BookingEntity> findOverlappedBookings(Long listingId, LocalDate checkIn, LocalDate checkOut);

    boolean existsByListingIdAndCheckOutDateAfter(Long listingId, LocalDate date);

    // stream(): convert to stream class
}
