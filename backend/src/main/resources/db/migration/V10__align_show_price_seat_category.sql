-- Rename seat_type to seat_category for consistency with seats.category
ALTER TABLE show_prices
    RENAME COLUMN seat_type TO seat_category;

-- Update the unique constraint to use the new column name
ALTER TABLE show_prices
    RENAME CONSTRAINT show_prices_show_id_seat_type_key
    TO show_prices_show_id_seat_category_key;

-- Restrict pricing categories to the five supported seat categories
ALTER TABLE show_prices
    ADD CONSTRAINT chk_show_price_seat_category
    CHECK (
        seat_category IN (
            'STANDARD',
            'PREMIUM',
            'RECLINER',
            'VIP',
            'ACCESSIBLE'
        )
    );