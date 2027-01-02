
package com.cineverse.backend.booking.service;

import com.cineverse.backend.booking.entity.Booking;
import com.cineverse.backend.booking.repository.BookingRepository;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@ConditionalOnProperty(
        name = "app.booking.expiration.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@Component
public class BookingExpirationScheduler {

    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private static final Logger log = LoggerFactory.getLogger(BookingExpirationScheduler.class);

    public BookingExpirationScheduler(
            BookingRepository bookingRepository,
            BookingService bookingService) {

        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    @Scheduled(fixedDelay = 30000)
    public void expirePendingBookings() {

        List<Booking> expiredBookings = bookingRepository.findAllByStatusAndExpiresAtBefore(
                "PENDING_PAYMENT",
                Instant.now());

        for (Booking booking : expiredBookings) {
            try {
                bookingService.expireBooking(booking.getBookingId());
            } catch (Exception exception) {
                log.error(
                        "Failed to expire booking: {}",
                        booking.getBookingId(),
                        exception);
            }
        }
    }
}
