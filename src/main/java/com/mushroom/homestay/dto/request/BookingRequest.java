package com.mushroom.homestay.dto.request;

import com.mushroom.homestay.enums.BookingType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingRequest {

    @NotNull(message = "Room ID is required")
    private Long roomId;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in date must be today or in the future")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    @Future(message = "Check-out date must be in the future")
    private LocalDate checkOutDate;

    @NotNull(message = "Check-in time is required")
    @FutureOrPresent(message = "Check-in time must be now or in the future")
    private LocalDateTime checkInTime;

    @NotNull(message = "Check-out time is required")
    @Future(message = "Check-out time must be in the future")
    private LocalDateTime checkOutTime;

    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "At least 1 guest is required")
    @Max(value = 20, message = "Maximum 20 guests allowed")
    private Integer numGuests;

    @NotNull(message = "Booking type is required")
    private BookingType bookingType = BookingType.HOURLY;

    private String specialRequests;

    @Min(value = 0, message = "Points used cannot be negative")
    private Integer pointsUsed = 0;
}
