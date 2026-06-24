package com.mushroom.homestay.dto.request;

import com.mushroom.homestay.enums.RoomStatus;
import com.mushroom.homestay.enums.RoomType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomRequest {

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @NotBlank(message = "Room name is required")
    private String name;

    private String description;

    @NotNull(message = "Room type is required")
    private RoomType roomType;

    private RoomStatus status = RoomStatus.AVAILABLE;

    @NotNull(message = "Price per night is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal pricePerNight;

    @DecimalMin(value = "0.0", inclusive = false, message = "Price per hour must be greater than 0")
    private BigDecimal pricePerHour;

    @Min(value = 1, message = "Minimum hourly duration must be at least 1")
    private Integer minHourlyDuration = 3;

    @Min(value = 1, message = "Maximum hourly duration must be at least 1")
    private Integer maxHourlyDuration = 24;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    private Integer capacity;

    private String amenities;

    private String thumbnailUrl;

    @NotNull(message = "Branch ID is required")
    private Long branchId;
}
