package com.mushroom.homestay.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data

public class ReviewResponse {
    private Long id;
    private Long userId;
    private String userFullName;
    private String userAvatarUrl;
    private Long roomId;
    private Long bookingId;
    private Integer rating;
    private String comment;
    private Boolean isVisible;
    private LocalDateTime createdAt;
}
