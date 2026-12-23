
ALTER TABLE bookings
ADD COLUMN hold_token UUID;

CREATE UNIQUE INDEX idx_bookings_hold_token
ON bookings (hold_token)
WHERE hold_token IS NOT NULL;
