package com.mushroom.homestay.dto.response;

import com.mushroom.homestay.enums.RoomStatus;
import com.mushroom.homestay.enums.RoomType;
import lombok.Data;

import java.math.BigDecimal;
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
    private Integer capacity;
    private String amenities;
    private String thumbnailUrl;
    private Double averageRating;
    private Integer totalReviews;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
}
