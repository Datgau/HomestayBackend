package com.mushroom.homestay.dto.response;

import com.mushroom.homestay.enums.RoomStatus;
import com.mushroom.homestay.enums.RoomType;
import lombok.Data;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class RoomResponse {
    private Long id;
    private String roomNumber;
    private String name;
    private String description;
    private RoomType roomType;
    private RoomStatus status;
    private BigDecimal pricePerNight;
    private BigDecimal pricePerHour; // From room entity or computed: pricePerNight / 24
    private Integer minHourlyDuration; // Minimum hours for hourly booking
    private Integer maxHourlyDuration; // Maximum hours for hourly booking
    private Integer capacity;
    private String amenities;
    private String thumbnailUrl;
    private Double averageRating;
    private Integer totalReviews;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    
    // Branch information
    private Long branchId;
    private String branchName;
    private String branchAddress;
    private String branchCity;
    private String branchProvince;
}
