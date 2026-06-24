-- Migration để thêm hỗ trợ cho booking type (hourly và multi-day)

-- Thêm cột price_per_hour và các cấu hình cho room
ALTER TABLE rooms 
ADD COLUMN price_per_hour DECIMAL(12,2) NULL AFTER price_per_night,
ADD COLUMN min_hourly_duration INT NOT NULL DEFAULT 3 AFTER price_per_hour,
ADD COLUMN max_hourly_duration INT NOT NULL DEFAULT 24 AFTER min_hourly_duration;

-- Thêm cột booking_type cho booking table
ALTER TABLE bookings 
ADD COLUMN booking_type VARCHAR(20) NOT NULL DEFAULT 'HOURLY' AFTER total_price;

-- Cập nhật giá per hour cho các room hiện tại (tính từ giá per night chia 24)
UPDATE rooms 
SET price_per_hour = ROUND(price_per_night / 24, 2) 
WHERE price_per_hour IS NULL;

-- Thêm constraint để đảm bảo booking_type hợp lệ
ALTER TABLE bookings 
ADD CONSTRAINT chk_booking_type 
CHECK (booking_type IN ('HOURLY', 'MULTI_DAY'));

-- Thêm index để tối ưu hóa query theo booking_type
CREATE INDEX idx_bookings_booking_type ON bookings(booking_type);
CREATE INDEX idx_bookings_type_status ON bookings(booking_type, status);

-- Comment để giải thích các field mới
ALTER TABLE rooms 
MODIFY COLUMN price_per_hour DECIMAL(12,2) COMMENT 'Giá phòng theo giờ, nếu NULL sẽ tính từ price_per_night/24',
MODIFY COLUMN min_hourly_duration INT COMMENT 'Thời gian đặt tối thiểu cho booking theo giờ (giờ)',
MODIFY COLUMN max_hourly_duration INT COMMENT 'Thời gian đặt tối đa cho booking theo giờ (giờ)';

ALTER TABLE bookings 
MODIFY COLUMN booking_type VARCHAR(20) COMMENT 'Loại booking: HOURLY (theo giờ) hoặc MULTI_DAY (nhiều ngày)';