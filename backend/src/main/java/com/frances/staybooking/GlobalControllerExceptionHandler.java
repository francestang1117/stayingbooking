package com.frances.staybooking;

import com.frances.staybooking.booking.DeleteBookingNotAllowedException;
import com.frances.staybooking.booking.InvalidBookingException;
import com.frances.staybooking.booking.ListingBookingsNotAllowedException;
import com.frances.staybooking.listing.DeleteListingNotAllowedException;
import com.frances.staybooking.listing.InvalidListingSearchException;
import com.frances.staybooking.model.ErrorResponse;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// global exception handler
@ControllerAdvice
public class GlobalControllerExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public final ResponseEntity<ErrorResponse> handleException(EntityNotFoundException e) {
        return new ResponseEntity<>(
                new ErrorResponse(
                        "Resource not found",
                        "resource_not_found"),
                        HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ListingBookingsNotAllowedException.class)
    public final ResponseEntity<ErrorResponse> handleException(ListingBookingsNotAllowedException e) {
        return new ResponseEntity<>(new ErrorResponse(
                "Cannot get listing bookings",
                "listing_bookings_not_allowed"),
                HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(DeleteBookingNotAllowedException.class)
    public final ResponseEntity<ErrorResponse> handleException(DeleteBookingNotAllowedException e) {
        return new ResponseEntity<>(new ErrorResponse(
                "Cannot delete booking",
                "delete_booking_not_allowed"),
                HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(InvalidBookingException.class)
    public final ResponseEntity<ErrorResponse> handleException(InvalidBookingException e) {
        return new ResponseEntity<>(
                new ErrorResponse(
                        e.getMessage(),
                        "invalid_booking_request"
                ),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(DeleteListingNotAllowedException.class)
    public final ResponseEntity<ErrorResponse> handleException(DeleteListingNotAllowedException e) {
        return new ResponseEntity<>(
                new ErrorResponse(
                        e.getMessage(),
                        "delete_listing_not_allowed"
                ),
                HttpStatus.FORBIDDEN
        );
    }

    @ExceptionHandler(InvalidListingSearchException.class)
    public final ResponseEntity<ErrorResponse> handleException(InvalidListingSearchException e) {
        return new ResponseEntity<>(
                new ErrorResponse(
                        e.getMessage(),
                        "invalid_search_request"
                ),
                HttpStatus.BAD_REQUEST
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public final ResponseEntity<ErrorResponse> handleException(MissingServletRequestParameterException e) {
        return new ResponseEntity<>(
                new ErrorResponse(
                        "Required request parameter is missing",
                        "missing_request_parameter"
                ),
                HttpStatus.BAD_REQUEST
        );
    }
}
