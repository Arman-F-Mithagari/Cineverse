
-- =========================================
-- V5: SHOW AND SEAT LAYOUT INTEGRITY
-- =========================================

-- 1. Ensure layout seat references are unique
-- across layout, screen and physical seat.

ALTER TABLE layout_seats
ADD CONSTRAINT uq_layout_seats_layout_screen_seat
UNIQUE (layout_id, screen_id, seat_id);


-- 2. Ensure each show, screen and layout
-- combination is uniquely identifiable.

ALTER TABLE shows
ADD CONSTRAINT uq_shows_show_screen_layout
UNIQUE (show_id, screen_id, layout_id);


-- 3. Add layout_id to show seat inventory.

ALTER TABLE show_seats
ADD COLUMN layout_id UUID;

-- Populate layout_id using the layout assigned
-- to each existing show.

UPDATE show_seats ss
SET layout_id = s.layout_id
FROM shows s
WHERE ss.show_id = s.show_id
  AND ss.screen_id = s.screen_id;

-- Require every inventory record to have a layout.

ALTER TABLE show_seats
ALTER COLUMN layout_id SET NOT NULL;


-- 4. Ensure the inventory belongs to the
-- exact layout assigned to its show.

ALTER TABLE show_seats
ADD CONSTRAINT fk_show_seats_show_layout
FOREIGN KEY (show_id, screen_id, layout_id)
REFERENCES shows (show_id, screen_id, layout_id);


-- 5. Ensure the physical seat exists in
-- that exact layout version.

ALTER TABLE show_seats
ADD CONSTRAINT fk_show_seats_layout_seat
FOREIGN KEY (layout_id, screen_id, seat_id)
REFERENCES layout_seats (layout_id, screen_id, seat_id);
