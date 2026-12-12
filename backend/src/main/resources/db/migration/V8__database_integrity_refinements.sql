
-- 1. Remove redundant booking seat indexes
DROP INDEX IF EXISTS idx_booking_seats_booking;
ALTER TABLE booking_seats
DROP CONSTRAINT IF EXISTS booking_seats_booking_seat_id_booking_id_key;

-- 2. Remove redundant show price index
DROP INDEX IF EXISTS idx_show_prices_show;

-- 3. Remove redundant movie version index
DROP INDEX IF EXISTS idx_movie_versions_movie;

-- 4. Remove redundant user role index
DROP INDEX IF EXISTS idx_user_roles_user;

-- 5. Replace movie version uniqueness rule
ALTER TABLE movie_versions
DROP CONSTRAINT movie_versions_movie_id_language_format_subtitle_language_key;

ALTER TABLE movie_versions
ADD CONSTRAINT uq_movie_versions_details
UNIQUE NULLS NOT DISTINCT
(movie_id, language, format, subtitle_language);
