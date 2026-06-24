package com.mushroom.homestay.enums;

/**
 * Enum để xác định loại booking
 */
public enum BookingType {
    HOURLY,    // Đặt theo giờ - tối thiểu 3 giờ trong cùng 1 ngày
    MULTI_DAY  // Đặt nhiều ngày - từ ngày này sang ngày khác
}