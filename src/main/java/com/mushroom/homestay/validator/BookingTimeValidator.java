package com.mushroom.homestay.validator;

import com.mushroom.homestay.dto.request.BookingRequest;
import com.mushroom.homestay.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

@Component
public class BookingTimeValidator {

    private static final long MIN_DURATION_HOURS = 3;
    private static final long MAX_DURATION_HOURS = 24; // Max 24 hours per booking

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

        // Validate minimum duration
        Duration duration = Duration.between(checkIn, checkOut);
        long hours = duration.toHours();
        
        if (hours < MIN_DURATION_HOURS) {
            throw new BusinessException(
                String.format("Minimum booking duration is %d hours. Your booking is only %d hours.", 
                    MIN_DURATION_HOURS, hours)
            );
        }

        // Validate maximum duration
        if (hours > MAX_DURATION_HOURS) {
            throw new BusinessException(
                String.format("Maximum booking duration is %d hours. Your booking is %d hours.", 
                    MAX_DURATION_HOURS, hours)
            );
        }

        // Validate booking is not in the past
        LocalDateTime now = LocalDateTime.now();
        if (checkIn.isBefore(now)) {
            throw new BusinessException("Cannot book a time slot in the past");
        }

        // Validate same day booking (optional constraint)
        if (!checkIn.toLocalDate().equals(checkOut.toLocalDate())) {
            throw new BusinessException("Hourly bookings must be within the same day. For multi-day stays, please contact us directly.");
        }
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