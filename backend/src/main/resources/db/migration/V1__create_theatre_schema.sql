
-- ==========================================
-- CINEVERSE DATABASE
-- V1: THEATRE AND AUDITORIUM
-- ==========================================

-- 1. Theatre chains
CREATE TABLE chains (
    chain_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(20),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);


-- 2. Theatres
CREATE TABLE theatres (
    theatre_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    chain_id UUID NOT NULL REFERENCES chains(chain_id),

    name VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    address TEXT NOT NULL,

    latitude NUMERIC(10,7),
    longitude NUMERIC(10,7),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'UNDER_MAINTENANCE')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (theatre_id, chain_id)
);

CREATE INDEX idx_theatres_chain
    ON theatres(chain_id);

CREATE INDEX idx_theatres_city
    ON theatres(city);


-- 3. Screens
CREATE TABLE screens (
    screen_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    theatre_id UUID NOT NULL,
    chain_id UUID NOT NULL,

    name VARCHAR(50) NOT NULL,
    screen_type VARCHAR(50),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'UNDER_MAINTENANCE')),

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    FOREIGN KEY (theatre_id, chain_id)
        REFERENCES theatres(theatre_id, chain_id),

    UNIQUE (theatre_id, name),
    UNIQUE (screen_id, theatre_id),
    UNIQUE (screen_id, chain_id)
);


-- 4. Auditorium layouts
CREATE TABLE layouts (
    layout_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    screen_id UUID NOT NULL REFERENCES screens(screen_id),

    version INTEGER NOT NULL CHECK (version > 0),

    layout_config JSONB NOT NULL DEFAULT '{}'::jsonb,
    model_url TEXT,

    is_active BOOLEAN NOT NULL DEFAULT FALSE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (screen_id, version),
    UNIQUE (layout_id, screen_id)
);

-- Only one active layout per screen
CREATE UNIQUE INDEX idx_active_layout
    ON layouts(screen_id)
    WHERE is_active = TRUE;


-- 5. Physical seats
CREATE TABLE seats (
    seat_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    screen_id UUID NOT NULL REFERENCES screens(screen_id),

    seat_code VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (screen_id, seat_code),
    UNIQUE (seat_id, screen_id)
);


-- 6. Seat positions in each layout version
CREATE TABLE layout_seats (
    layout_id UUID NOT NULL,
    screen_id UUID NOT NULL,
    seat_id UUID NOT NULL,

    row_label VARCHAR(10) NOT NULL,
    seat_number INTEGER NOT NULL CHECK (seat_number > 0),

    position_x NUMERIC(10,3) NOT NULL,
    position_y NUMERIC(10,3) NOT NULL,
    rotation NUMERIC(8,3) NOT NULL DEFAULT 0,

    seat_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD',

    PRIMARY KEY (layout_id, seat_id),

    FOREIGN KEY (layout_id, screen_id)
        REFERENCES layouts(layout_id, screen_id),

    FOREIGN KEY (seat_id, screen_id)
        REFERENCES seats(seat_id, screen_id),

    UNIQUE (layout_id, row_label, seat_number)
);

CREATE INDEX idx_layout_seats_seat
    ON layout_seats(seat_id);

-- ==========================================
-- END OF V1
-- ==========================================
