-- Ensure currency supports three-character ISO currency codes
ALTER TABLE show_prices
    ALTER COLUMN currency DROP DEFAULT;

ALTER TABLE show_prices
    ALTER COLUMN currency TYPE VARCHAR(3)
    USING BTRIM(currency::text);

ALTER TABLE show_prices
    ALTER COLUMN currency SET DEFAULT 'INR';

-- Standardize monetary precision
ALTER TABLE show_prices
    ALTER COLUMN price TYPE NUMERIC(10, 2);