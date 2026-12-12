
-- =========================================
-- V6: BOOKING AND SHOW INTEGRITY
-- =========================================

-- 1. Make the booking and show combination
-- uniquely identifiable.

ALTER TABLE bookings
ADD CONSTRAINT uq_bookings_booking_show
UNIQUE (booking_id, show_id);


-- 2. Ensure every booking seat belongs
-- to the same show as its parent booking.

ALTER TABLE booking_seats
ADD CONSTRAINT fk_booking_seats_booking_show
FOREIGN KEY (booking_id, show_id)
REFERENCES bookings (booking_id, show_id);
