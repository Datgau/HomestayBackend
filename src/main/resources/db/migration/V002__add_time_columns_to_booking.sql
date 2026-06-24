-- Migration to add time-based booking columns
-- This allows hourly booking (minimum 3 hours) instead of just daily booking

ALTER TABLE bookings
    ADD COLUMN check_in_time TIMESTAMP,
    ADD COLUMN check_out_time TIMESTAMP;

-- Update existing bookings to have time information based on their dates
-- Set check-in time to 15:00 (3 PM) and check-out time to 11:00 next day for existing records
UPDATE bookings 
SET 
    check_in_time = CONCAT(check_in_date, ' 15:00:00'),
    check_out_time = CONCAT(check_out_date, ' 11:00:00')
WHERE check_in_time IS NULL OR check_out_time IS NULL;

-- Make the new columns NOT NULL after populating existing data
ALTER TABLE bookings
    ALTER COLUMN check_in_time SET NOT NULL,
    ALTER COLUMN check_out_time SET NOT NULL;

-- Add index for better query performance on time-based searches
CREATE INDEX idx_bookings_time_overlap 
ON bookings (room_id, check_in_time, check_out_time, status);

-- Add constraint to ensure check_out_time is after check_in_time
ALTER TABLE bookings
    ADD CONSTRAINT chk_booking_time_order 
    CHECK (check_out_time > check_in_time);

-- Add constraint to ensure minimum booking duration of 3 hours
ALTER TABLE bookings
    ADD CONSTRAINT chk_booking_min_duration 
    CHECK (EXTRACT(EPOCH FROM (check_out_time - check_in_time)) >= 10800); -- 3 hours = 10800 seconds