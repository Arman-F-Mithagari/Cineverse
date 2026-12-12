
-- =========================================
-- V7: BOOKED SEAT CONSISTENCY
-- =========================================

-- 1. Create a unique reference for the
-- booking, show and physical seat combination.

ALTER TABLE booking_seats
ADD CONSTRAINT uq_booking_seats_booking_show_seat
UNIQUE (booking_id, show_id, seat_id);


-- 2. Ensure every booked inventory seat
-- has a matching booking seat record.

ALTER TABLE show_seats
ADD CONSTRAINT fk_show_seats_booking_seat
FOREIGN KEY (booking_id, show_id, seat_id)
REFERENCES booking_seats (booking_id, show_id, seat_id);
