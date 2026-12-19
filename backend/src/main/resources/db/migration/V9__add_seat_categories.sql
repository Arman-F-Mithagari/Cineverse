ALTER TABLE seats
ADD COLUMN category VARCHAR(20) NOT NULL DEFAULT 'STANDARD';

ALTER TABLE seats
ADD CONSTRAINT chk_seat_category
CHECK (
    category IN (
        'STANDARD',
        'PREMIUM',
        'RECLINER',
        'VIP',
        'ACCESSIBLE'
    )
);