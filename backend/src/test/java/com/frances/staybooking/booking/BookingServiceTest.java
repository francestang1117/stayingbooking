package com.frances.staybooking.booking;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.frances.staybooking.model.BookingEntity;
import com.frances.staybooking.repository.BookingRepository;
import com.frances.staybooking.repository.ListingRepository;

@ExtendWith(MockitoExtension.class)
public class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ListingRepository listingRepository;

    @InjectMocks
    private BookingService bookingService;

    private final LocalDate today = LocalDate.now();

    @Test
    void createBooking_success() {
        when(bookingRepository.findOverlappedBookings(any(), any(), any()))
                .thenReturn(List.of());

        assertDoesNotThrow(()
                -> bookingService.createBooking(1L, 1L, today.plusDays(1), today.plusDays(5))
        );

        verify(bookingRepository, times(1)).save(any(BookingEntity.class));
    }

    @Test
    void createBooking_pastCheckinDate_throwsException() {
        InvalidBookingException exception = assertThrows(InvalidBookingException.class, ()
                -> bookingService.createBooking(1L, 1L, today.minusDays(1), today.plusDays(5))
        );
        assertEquals("Check-in date must be in the future.", exception.getMessage());
    }

    @Test
    void createBooking_checkinAfterCheckout_throwsException() {
        assertThrows(InvalidBookingException.class, ()
                -> bookingService.createBooking(1L, 1L, today.plusDays(5), today.plusDays(1))
        );
    }

    @Test
    void createBooking_datesOverlap_throwsException() {
        when(bookingRepository.findOverlappedBookings(any(), any(), any()))
                .thenReturn(List.of(new BookingEntity()));

        assertThrows(InvalidBookingException.class, ()
                -> bookingService.createBooking(1L, 1L, today.plusDays(1), today.plusDays(5))
        );
    }

    @Test
    void deleteBooking_wrongGuest_throwsException() {
        BookingEntity booking = new BookingEntity(1L, 99L, 1L, today.plusDays(5), today.plusDays(10));
        when(bookingRepository.getReferenceById(1L)).thenReturn(booking);

        assertThrows(DeleteBookingNotAllowedException.class, ()
                -> bookingService.deleteBooking(1L, 1L)
        );
    }

    @Test
    void deleteBooking_alreadyStarted_throwsException() {
        BookingEntity booking = new BookingEntity(1L, 1L, 1L, today.minusDays(1), today.plusDays(5));
        when(bookingRepository.getReferenceById(1L)).thenReturn(booking);

        assertThrows(DeleteBookingNotAllowedException.class, ()
                -> bookingService.deleteBooking(1L, 1L)
        );
    }
}

