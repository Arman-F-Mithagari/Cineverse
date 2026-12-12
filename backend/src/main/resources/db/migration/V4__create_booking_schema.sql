
-- =========================================
-- V4: BOOKING AND SEAT INVENTORY
-- =========================================

-- 1. Bookings
CREATE TABLE bookings (
    booking_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(user_id),
    show_id UUID NOT NULL REFERENCES shows(show_id),
    booking_reference VARCHAR(30) NOT NULL UNIQUE,

    status VARCHAR(25) NOT NULL DEFAULT 'PENDING_PAYMENT'
        CHECK (status IN (
            'PENDING_PAYMENT',
            'CONFIRMED',
            'EXPIRED',
            'CANCELLED',
            'REFUND_PENDING',
            'REFUNDED'
        )),

    subtotal NUMERIC(10,2) NOT NULL CHECK (subtotal >= 0),
    convenience_fee NUMERIC(10,2) NOT NULL DEFAULT 0
        CHECK (convenience_fee >= 0),
    total_amount NUMERIC(10,2) NOT NULL CHECK (total_amount >= 0),
    currency CHAR(3) NOT NULL DEFAULT 'INR',

    expires_at TIMESTAMPTZ,
    confirmed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CHECK (total_amount = subtotal + convenience_fee)
);

CREATE INDEX idx_bookings_user ON bookings(user_id);
CREATE INDEX idx_bookings_show ON bookings(show_id);
CREATE INDEX idx_bookings_status ON bookings(status);


-- 2. Show seat inventory
CREATE TABLE show_seats (
    show_id UUID NOT NULL,
    seat_id UUID NOT NULL,
    screen_id UUID NOT NULL,

    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
        CHECK (status IN (
            'AVAILABLE',
            'HELD',
            'BOOKED',
            'BLOCKED'
        )),

    hold_token UUID,
    hold_expires_at TIMESTAMPTZ,
    booking_id UUID REFERENCES bookings(booking_id),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    PRIMARY KEY (show_id, seat_id),

    FOREIGN KEY (show_id, screen_id)
        REFERENCES shows(show_id, screen_id),

    FOREIGN KEY (seat_id, screen_id)
        REFERENCES seats(seat_id, screen_id),

    CHECK (
        (status = 'HELD'
            AND hold_token IS NOT NULL
            AND hold_expires_at IS NOT NULL)
        OR
        (status <> 'HELD'
            AND hold_token IS NULL
            AND hold_expires_at IS NULL)
    ),

    CHECK (
        (status = 'BOOKED' AND booking_id IS NOT NULL)
        OR
        (status <> 'BOOKED' AND booking_id IS NULL)
    )
);

CREATE INDEX idx_show_seats_status
    ON show_seats(show_id, status);

CREATE INDEX idx_show_seats_hold_expiry
    ON show_seats(hold_expires_at)
    WHERE status = 'HELD';


-- 3. Booking seats
CREATE TABLE booking_seats (
    booking_seat_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id UUID NOT NULL REFERENCES bookings(booking_id),
    show_id UUID NOT NULL,
    seat_id UUID NOT NULL,

    seat_label VARCHAR(30) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (show_id, seat_id)
        REFERENCES show_seats(show_id, seat_id),

    UNIQUE (booking_id, seat_id),
    UNIQUE (booking_seat_id, booking_id)
);

CREATE INDEX idx_booking_seats_booking
    ON booking_seats(booking_id);


-- 4. Payments
CREATE TABLE payments (
    payment_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_id UUID NOT NULL REFERENCES bookings(booking_id),

    gateway VARCHAR(50) NOT NULL,
    gateway_reference VARCHAR(150),
    amount NUMERIC(10,2) NOT NULL CHECK (amount > 0),
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    payment_method VARCHAR(50),

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'SUCCESS',
            'FAILED',
            'CANCELLED',
            'REFUNDED',
            'PARTIALLY_REFUNDED'
        )),

    idempotency_key VARCHAR(150) NOT NULL UNIQUE,
    paid_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (gateway, gateway_reference)
);

CREATE INDEX idx_payments_booking
    ON payments(booking_id);


-- 5. Payment events
CREATE TABLE payment_events (
    payment_event_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id UUID REFERENCES payments(payment_id),

    gateway VARCHAR(50) NOT NULL,
    gateway_event_id VARCHAR(150) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL,

    processed BOOLEAN NOT NULL DEFAULT FALSE,
    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMPTZ,

    UNIQUE (gateway, gateway_event_id)
);

CREATE INDEX idx_payment_events_payment
    ON payment_events(payment_id);


-- 6. Tickets
CREATE TABLE tickets (
    ticket_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    booking_seat_id UUID NOT NULL UNIQUE
        REFERENCES booking_seats(booking_seat_id),

    ticket_code VARCHAR(100) NOT NULL UNIQUE,
    qr_token_hash TEXT NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN (
            'ACTIVE',
            'USED',
            'CANCELLED'
        )),

    issued_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    used_at TIMESTAMPTZ
);

CREATE INDEX idx_tickets_status
    ON tickets(status);


-- 7. Ticket scans
CREATE TABLE ticket_scans (
    ticket_scan_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    ticket_id UUID NOT NULL REFERENCES tickets(ticket_id),
    scanned_by UUID NOT NULL REFERENCES users(user_id),

    result VARCHAR(20) NOT NULL
        CHECK (result IN (
            'VALID',
            'ALREADY_USED',
            'CANCELLED',
            'INVALID'
        )),

    scanned_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    device_info TEXT
);

CREATE INDEX idx_ticket_scans_ticket
    ON ticket_scans(ticket_id);


-- 8. Refunds
CREATE TABLE refunds (
    refund_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id UUID NOT NULL REFERENCES payments(payment_id),

    gateway_refund_reference VARCHAR(150),
    amount NUMERIC(10,2) NOT NULL CHECK (amount > 0),
    reason TEXT,

    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN (
            'PENDING',
            'PROCESSING',
            'SUCCESS',
            'FAILED'
        )),

    requested_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ,

    UNIQUE (gateway_refund_reference)
);

CREATE INDEX idx_refunds_payment
    ON refunds(payment_id);
