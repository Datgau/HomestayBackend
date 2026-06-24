package com.mushroom.homestay.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponse {

    private Long id;
    private String name;
    private String address;
    private String city;
    private String province;
    private String postalCode;
    private String country;
    private String phoneNumber;
    private String email;
    private String description;
    private Double latitude;
    private Double longitude;
    private Boolean isActive;
    private String managerName;
    private String operatingHours;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Additional fields for convenience
    private Long totalRooms;
    private Long availableRooms;
    private String fullAddress;
}