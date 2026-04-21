package com.frances.staybooking.model;

import java.time.LocalDate;

// create booking request
public record BookingRequest(
        long listingId,
        LocalDate checkInDate,
        LocalDate checkOutDate
) {
}
