
package com.cineverse.backend.booking.service;

import com.cineverse.backend.booking.dto.BookingResponse;
import com.cineverse.backend.booking.dto.CreateBookingRequest;
import com.cineverse.backend.booking.entity.Booking;
import com.cineverse.backend.booking.entity.BookingSeat;
import com.cineverse.backend.booking.repository.BookingRepository;
import com.cineverse.backend.booking.repository.BookingSeatRepository;

import com.cineverse.backend.show.entity.Show;
import com.cineverse.backend.show.entity.ShowPrice;
import com.cineverse.backend.show.entity.ShowSeat;
import com.cineverse.backend.show.repository.ShowRepository;
import com.cineverse.backend.show.repository.ShowPriceRepository;
import com.cineverse.backend.show.repository.ShowSeatRepository;

import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.repository.LayoutSeatRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class BookingService {

        private static final int HOLD_DURATION_MINUTES = 5;
        private static final BigDecimal CONVENIENCE_FEE = BigDecimal.ZERO;

        private final BookingRepository bookingRepository;
        private final BookingSeatRepository bookingSeatRepository;
        private final ShowRepository showRepository;
        private final ShowSeatRepository showSeatRepository;
        private final ShowPriceRepository showPriceRepository;
        private final LayoutSeatRepository layoutSeatRepository;

        private final SecureRandom secureRandom = new SecureRandom();

        public BookingService(
                        BookingRepository bookingRepository,
                        BookingSeatRepository bookingSeatRepository,
                        ShowRepository showRepository,
                        ShowSeatRepository showSeatRepository,
                        ShowPriceRepository showPriceRepository,
                        LayoutSeatRepository layoutSeatRepository) {

                this.bookingRepository = bookingRepository;
                this.bookingSeatRepository = bookingSeatRepository;
                this.showRepository = showRepository;
                this.showSeatRepository = showSeatRepository;
                this.showPriceRepository = showPriceRepository;
                this.layoutSeatRepository = layoutSeatRepository;
        }

        @Transactional
        public BookingResponse createBooking(
                        UUID userId,
                        CreateBookingRequest request) {

                UUID showId = request.showId();
                List<UUID> requestedSeatIds = request.seatIds();

                if (requestedSeatIds == null || requestedSeatIds.isEmpty()) {
                        throw new IllegalArgumentException(
                                        "Select at least one seat");
                }

                if (requestedSeatIds.size() > 10) {
                        throw new IllegalArgumentException(
                                        "You can select a maximum of 10 seats");
                }

                Set<UUID> uniqueSeatIds = new HashSet<>(requestedSeatIds);

                if (uniqueSeatIds.size() != requestedSeatIds.size()) {
                        throw new IllegalArgumentException(
                                        "Duplicate seat IDs are not allowed");
                }

                Show show = showRepository.findById(showId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Show not found"));

                if (!"SCHEDULED".equals(show.getStatus())) {
                        throw new IllegalArgumentException(
                                        "This show is not available for booking");
                }

                Instant now = Instant.now();

                if (!show.getStartAt().isAfter(now)) {
                        throw new IllegalArgumentException(
                                        "Booking is closed for this show");
                }

                List<ShowSeat> lockedSeats = showSeatRepository.findSeatsForUpdate(
                                showId,
                                requestedSeatIds.stream().sorted().toList());

                if (lockedSeats.size() != requestedSeatIds.size()) {
                        throw new IllegalArgumentException(
                                        "One or more selected seats do not belong to this show");
                }

                Map<UUID, ShowSeat> showSeatMap = new HashMap<>();

                for (ShowSeat showSeat : lockedSeats) {

                        if (!"AVAILABLE".equals(showSeat.getStatus())) {
                                throw new IllegalStateException(
                                                "Seat is not available: " + showSeat.getSeatId());
                        }

                        showSeatMap.put(showSeat.getSeatId(), showSeat);
                }

                List<LayoutSeat> layoutSeats = layoutSeatRepository.findAllByLayoutId(show.getLayoutId());

                Map<UUID, LayoutSeat> layoutSeatMap = new HashMap<>();

                for (LayoutSeat layoutSeat : layoutSeats) {
                        layoutSeatMap.put(layoutSeat.getSeatId(), layoutSeat);
                }

                List<ShowPrice> showPrices = showPriceRepository.findAllByShowId(showId);

                Map<String, BigDecimal> priceMap = new HashMap<>();

                for (ShowPrice showPrice : showPrices) {
                        priceMap.put(
                                        showPrice.getSeatCategory(),
                                        showPrice.getPrice());
                }

                UUID holdToken = UUID.randomUUID();
                Instant expiresAt = now.plusSeconds(
                                HOLD_DURATION_MINUTES * 60L);

                BigDecimal subtotal = BigDecimal.ZERO;

                List<BookingSeat> bookingSeats = new ArrayList<>();

                for (UUID seatId : requestedSeatIds) {

                        LayoutSeat layoutSeat = layoutSeatMap.get(seatId);

                        if (layoutSeat == null) {
                                throw new IllegalArgumentException(
                                                "Seat does not belong to the show's layout: " + seatId);
                        }

                        String seatCategory = layoutSeat.getSeatType();

                        BigDecimal seatPrice = priceMap.get(seatCategory);

                        if (seatPrice == null) {
                                throw new IllegalArgumentException(
                                                "Price not configured for seat category: "
                                                                + seatCategory);
                        }

                        ShowSeat showSeat = showSeatMap.get(seatId);

                        showSeat.hold(holdToken, expiresAt);

                        subtotal = subtotal.add(seatPrice);

                        String seatLabel = layoutSeat.getRowLabel()
                                        + layoutSeat.getSeatNumber();

                        bookingSeats.add(
                                        new BookingSeat(
                                                        null,
                                                        showId,
                                                        seatId,
                                                        seatLabel,
                                                        seatPrice));
                }

                BigDecimal totalAmount = subtotal.add(CONVENIENCE_FEE);

                String bookingReference = generateBookingReference();

                Booking booking = new Booking(
                                userId,
                                showId,
                                bookingReference,
                                holdToken,
                                subtotal,
                                CONVENIENCE_FEE,
                                totalAmount,
                                expiresAt);

                Booking savedBooking = bookingRepository.saveAndFlush(booking);

                List<BookingSeat> finalBookingSeats = new ArrayList<>();

                for (BookingSeat bookingSeat : bookingSeats) {

                        finalBookingSeats.add(
                                        new BookingSeat(
                                                        savedBooking.getBookingId(),
                                                        bookingSeat.getShowId(),
                                                        bookingSeat.getSeatId(),
                                                        bookingSeat.getSeatLabel(),
                                                        bookingSeat.getPrice()));
                }

                bookingSeatRepository.saveAll(finalBookingSeats);

                return new BookingResponse(
                                savedBooking.getBookingId(),
                                savedBooking.getBookingReference(),
                                showId,
                                requestedSeatIds,
                                holdToken,
                                savedBooking.getStatus(),
                                subtotal,
                                CONVENIENCE_FEE,
                                totalAmount,
                                "INR",
                                expiresAt);
        }

        @Transactional
        public void confirmBookingAfterPayment(UUID bookingId) {

                // 1. Lock the booking first
                Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Booking not found"));

                if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
                        throw new IllegalStateException(
                                        "Only pending bookings can be confirmed");
                }

                Instant now = Instant.now();

                // 2. Verify booking payment window
                if (booking.getExpiresAt() == null
                                || !booking.getExpiresAt().isAfter(now)) {
                        throw new IllegalStateException(
                                        "Booking payment window has expired");
                }

                UUID holdToken = booking.getHoldToken();

                if (holdToken == null) {
                        throw new IllegalStateException(
                                        "Booking has no active hold token");
                }

                // 3. Lock booking-seat records
                List<BookingSeat> bookingSeats = bookingSeatRepository.findAllByBookingIdForUpdate(bookingId);

                if (bookingSeats.isEmpty()) {
                        throw new IllegalStateException(
                                        "Booking has no associated seats");
                }

                List<UUID> seatIds = bookingSeats.stream()
                                .map(BookingSeat::getSeatId)
                                .sorted()
                                .toList();

                // 4. Lock corresponding show-seat records
                List<ShowSeat> showSeats = showSeatRepository.findSeatsForUpdate(
                                booking.getShowId(),
                                seatIds);

                if (showSeats.size() != seatIds.size()) {
                        throw new IllegalStateException(
                                        "Booking seat inventory is inconsistent");
                }

                // 5. Verify every seat belongs to this booking's active hold
                for (ShowSeat showSeat : showSeats) {

                        if (!"HELD".equals(showSeat.getStatus())
                                        || !holdToken.equals(showSeat.getHoldToken())
                                        || showSeat.getHoldExpiresAt() == null
                                        || !showSeat.getHoldExpiresAt().isAfter(now)) {

                                throw new IllegalStateException(
                                                "Seat hold is invalid or expired: "
                                                                + showSeat.getSeatId());
                        }
                }

                // 6. Book all seats
                for (ShowSeat showSeat : showSeats) {
                        showSeat.book(bookingId);
                }

                // 7. Confirm the booking
                booking.confirm();
        }

        @Transactional
        public boolean expireBooking(UUID bookingId) {

                // 1. Lock the booking
                Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Booking not found"));

                // 2. Only pending bookings can expire
                if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
                        return false;
                }

                Instant now = Instant.now();

                // 3. Verify the payment window has expired
                if (booking.getExpiresAt() == null
                                || booking.getExpiresAt().isAfter(now)) {
                        return false;
                }

                UUID holdToken = booking.getHoldToken();

                if (holdToken == null) {
                        throw new IllegalStateException(
                                        "Pending booking has no hold token");
                }

                // 4. Retrieve and lock booking seats
                List<BookingSeat> bookingSeats = bookingSeatRepository.findAllByBookingIdForUpdate(
                                bookingId);

                if (bookingSeats.isEmpty()) {
                        throw new IllegalStateException(
                                        "Booking has no associated seats");
                }

                List<UUID> seatIds = bookingSeats.stream()
                                .map(BookingSeat::getSeatId)
                                .sorted()
                                .toList();

                // 5. Lock corresponding show seats
                List<ShowSeat> showSeats = showSeatRepository.findSeatsForUpdate(
                                booking.getShowId(),
                                seatIds);

                if (showSeats.size() != seatIds.size()) {
                        throw new IllegalStateException(
                                        "Booking seat inventory is inconsistent");
                }

                // 6. Release only seats still held by this booking
                for (ShowSeat showSeat : showSeats) {

                        if ("HELD".equals(showSeat.getStatus())
                                        && holdToken.equals(showSeat.getHoldToken())) {

                                if (showSeat.getHoldExpiresAt() == null
                                                || showSeat.getHoldExpiresAt().isAfter(now)) {

                                        throw new IllegalStateException(
                                                        "Seat hold has not expired: "
                                                                        + showSeat.getSeatId());
                                }

                                showSeat.releaseHold();
                        }

                        // AVAILABLE, held by another booking, or BOOKED:
                        // Do not modify the seat.
                }

                // 7. Mark the original booking as expired
                booking.expire();

                return true;
        }

        private String generateBookingReference() {

                String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

                StringBuilder reference = new StringBuilder("CV");

                for (int i = 0; i < 18; i++) {
                        reference.append(
                                        characters.charAt(
                                                        secureRandom.nextInt(characters.length())));
                }

                String result = reference.toString();

                if (bookingRepository.existsByBookingReference(result)) {
                        return generateBookingReference();
                }

                return result;
        }
}
