
-- =========================================
-- V2: MOVIES AND SHOW MANAGEMENT
-- =========================================

-- 1. Movies
CREATE TABLE movies (
    movie_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(200) NOT NULL,
    description TEXT,
    duration_minutes INTEGER NOT NULL
        CHECK (duration_minutes > 0),
    release_date DATE,
    certification VARCHAR(20),
    poster_url TEXT,
    backdrop_url TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'UPCOMING')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_movies_title ON movies(title);
CREATE INDEX idx_movies_status ON movies(status);


-- 2. Movie versions
CREATE TABLE movie_versions (
    movie_version_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    movie_id UUID NOT NULL REFERENCES movies(movie_id),
    language VARCHAR(50) NOT NULL,
    format VARCHAR(30) NOT NULL DEFAULT '2D',
    subtitle_language VARCHAR(50),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (movie_id, language, format, subtitle_language),
    UNIQUE (movie_version_id, movie_id)
);

CREATE INDEX idx_movie_versions_movie
    ON movie_versions(movie_id);


-- 3. Shows
CREATE TABLE shows (
    show_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    movie_version_id UUID NOT NULL
        REFERENCES movie_versions(movie_version_id),
    screen_id UUID NOT NULL,
    layout_id UUID NOT NULL,
    start_at TIMESTAMPTZ NOT NULL,
    end_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED'
        CHECK (status IN (
            'SCHEDULED',
            'OPEN',
            'CANCELLED',
            'COMPLETED'
        )),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CHECK (end_at > start_at),

    FOREIGN KEY (layout_id, screen_id)
        REFERENCES layouts(layout_id, screen_id),

    UNIQUE (show_id, screen_id)
);

CREATE INDEX idx_shows_screen_time
    ON shows(screen_id, start_at, end_at);

CREATE INDEX idx_shows_movie_version
    ON shows(movie_version_id);

CREATE INDEX idx_shows_status
    ON shows(status);


-- 4. Show prices
CREATE TABLE show_prices (
    show_price_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    show_id UUID NOT NULL REFERENCES shows(show_id),
    seat_type VARCHAR(30) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    currency CHAR(3) NOT NULL DEFAULT 'INR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (show_id, seat_type)
);

CREATE INDEX idx_show_prices_show
    ON show_prices(show_id);
