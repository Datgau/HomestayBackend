package com.mushroom.homestay.dto.response;

import com.mushroom.homestay.enums.Role;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private String address;
    private String avatarUrl;
    private Role role;
    private Integer loyaltyPoints;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
