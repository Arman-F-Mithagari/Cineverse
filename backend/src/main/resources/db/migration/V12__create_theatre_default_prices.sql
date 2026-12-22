
CREATE TABLE theatre_default_prices (
    theatre_default_price_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    theatre_id UUID NOT NULL
        REFERENCES theatres(theatre_id),

    seat_category VARCHAR(30) NOT NULL,

    price NUMERIC(10, 2) NOT NULL,

    currency VARCHAR(3) NOT NULL DEFAULT 'INR',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT theatre_default_prices_theatre_category_key
        UNIQUE (theatre_id, seat_category),

    CONSTRAINT chk_theatre_default_price_category
        CHECK (
            seat_category IN (
                'STANDARD',
                'PREMIUM',
                'RECLINER',
                'VIP',
                'ACCESSIBLE'
            )
        ),

    CONSTRAINT chk_theatre_default_price_non_negative
        CHECK (price >= 0)
);
