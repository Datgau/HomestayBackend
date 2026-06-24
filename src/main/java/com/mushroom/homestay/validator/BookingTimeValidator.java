package com.mushroom.homestay.validator;

import com.mushroom.homestay.dto.request.BookingRequest;
import com.mushroom.homestay.enums.BookingType;
import com.mushroom.homestay.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class BookingTimeValidator {

    private static final long MIN_HOURLY_DURATION_HOURS = 3;
    private static final long MAX_HOURLY_DURATION_HOURS = 24; // Max 24 hours per hourly booking
    private static final long MIN_MULTIDAY_DURATION_HOURS = 24; // Min 1 day for multi-day booking

    public void validateBookingTime(BookingRequest request) {
        if (request.getCheckInTime() == null || request.getCheckOutTime() == null) {
            throw new BusinessException("Check-in and check-out times are required");
        }

        LocalDateTime checkIn = request.getCheckInTime();
        LocalDateTime checkOut = request.getCheckOutTime();

        // Validate check-out is after check-in
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException("Check-out time must be after check-in time");
        }

        // Validate booking is not in the past
        LocalDateTime now = LocalDateTime.now();
        if (checkIn.isBefore(now)) {
            throw new BusinessException("Cannot book a time slot in the past");
        }

        // Calculate duration
        Duration duration = Duration.between(checkIn, checkOut);
        long hours = duration.toHours();

        // Validate based on booking type
        BookingType bookingType = request.getBookingType();
        if (bookingType == BookingType.HOURLY) {
            validateHourlyBooking(checkIn, checkOut, hours);
        } else if (bookingType == BookingType.MULTI_DAY) {
            validateMultiDayBooking(checkIn, checkOut, hours);
        }
    }

    private void validateHourlyBooking(LocalDateTime checkIn, LocalDateTime checkOut, long hours) {
        // Validate minimum duration for hourly booking
        if (hours < MIN_HOURLY_DURATION_HOURS) {
            throw new BusinessException(
                String.format("Minimum booking duration for hourly booking is %d hours. Your booking is only %d hours.", 
                    MIN_HOURLY_DURATION_HOURS, hours)
            );
        }

        // Validate maximum duration for hourly booking
        if (hours > MAX_HOURLY_DURATION_HOURS) {
            throw new BusinessException(
                String.format("Maximum booking duration for hourly booking is %d hours. Your booking is %d hours. Please use multi-day booking for longer stays.", 
                    MAX_HOURLY_DURATION_HOURS, hours)
            );
        }

        // Validate same day booking for hourly booking
        if (!checkIn.toLocalDate().equals(checkOut.toLocalDate())) {
            throw new BusinessException("Hourly bookings must be within the same day. For multi-day stays, please use multi-day booking mode.");
        }
    }

    private void validateMultiDayBooking(LocalDateTime checkIn, LocalDateTime checkOut, long hours) {
        // Validate minimum duration for multi-day booking
        if (hours < MIN_MULTIDAY_DURATION_HOURS) {
            throw new BusinessException(
                String.format("Minimum booking duration for multi-day booking is %d hours (1 day). Your booking is only %d hours. Please use hourly booking for shorter stays.", 
                    MIN_MULTIDAY_DURATION_HOURS, hours)
            );
        }

        // For multi-day booking, we allow cross-day booking
        // No same-day restriction for multi-day bookings
    }

    public void validateBusinessHours(LocalDateTime checkIn, LocalDateTime checkOut) {
        // Optional: Validate business hours (e.g., 6 AM to 11 PM)
        int checkInHour = checkIn.getHour();
        int checkOutHour = checkOut.getHour();
        
        if (checkInHour < 6 || checkInHour > 23) {
            throw new BusinessException("Check-in time must be between 6:00 AM and 11:00 PM");
        }
        
        if (checkOutHour < 6 || checkOutHour > 23) {
            throw new BusinessException("Check-out time must be between 6:00 AM and 11:00 PM");
        }
    }
}