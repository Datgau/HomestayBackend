package com.mushroom.homestay.mapper;

import com.mushroom.homestay.dto.request.BranchRequest;
import com.mushroom.homestay.dto.response.BranchResponse;
import com.mushroom.homestay.entity.Branch;
import com.mushroom.homestay.enums.RoomStatus;
import org.springframework.stereotype.Component;

@Component
public class BranchMapper {

    public Branch toEntity(BranchRequest request) {
        return Branch.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .province(request.getProvince())
                .postalCode(request.getPostalCode())
                .country(request.getCountry())
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .description(request.getDescription())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .isActive(request.getIsActive())
                .managerName(request.getManagerName())
                .operatingHours(request.getOperatingHours())
                .build();
    }

    public BranchResponse toResponse(Branch branch) {
        String fullAddress = buildFullAddress(branch);
        
        long totalRooms = branch.getRooms() != null ? branch.getRooms().size() : 0;
        long availableRooms = branch.getRooms() != null ? 
            branch.getRooms().stream()
                .filter(room -> room.getStatus() == RoomStatus.AVAILABLE)
                .count() : 0;

        return BranchResponse.builder()
                .id(branch.getId())
                .name(branch.getName())
                .address(branch.getAddress())
                .city(branch.getCity())
                .province(branch.getProvince())
                .postalCode(branch.getPostalCode())
                .country(branch.getCountry())
                .phoneNumber(branch.getPhoneNumber())
                .email(branch.getEmail())
                .description(branch.getDescription())
                .latitude(branch.getLatitude())
                .longitude(branch.getLongitude())
                .isActive(branch.getIsActive())
                .managerName(branch.getManagerName())
                .operatingHours(branch.getOperatingHours())
                .createdAt(branch.getCreatedAt())
                .updatedAt(branch.getUpdatedAt())
                .totalRooms(totalRooms)
                .availableRooms(availableRooms)
                .fullAddress(fullAddress)
                .build();
    }

    public void updateEntity(Branch branch, BranchRequest request) {
        branch.setName(request.getName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setProvince(request.getProvince());
        branch.setPostalCode(request.getPostalCode());
        branch.setCountry(request.getCountry());
        branch.setPhoneNumber(request.getPhoneNumber());
        branch.setEmail(request.getEmail());
        branch.setDescription(request.getDescription());
        branch.setLatitude(request.getLatitude());
        branch.setLongitude(request.getLongitude());
        branch.setIsActive(request.getIsActive());
        branch.setManagerName(request.getManagerName());
        branch.setOperatingHours(request.getOperatingHours());
    }

    private String buildFullAddress(Branch branch) {
        StringBuilder fullAddress = new StringBuilder();
        
        if (branch.getAddress() != null && !branch.getAddress().trim().isEmpty()) {
            fullAddress.append(branch.getAddress());
        }
        
        if (branch.getCity() != null && !branch.getCity().trim().isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(", ");
            fullAddress.append(branch.getCity());
        }
        
        if (branch.getProvince() != null && !branch.getProvince().trim().isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(", ");
            fullAddress.append(branch.getProvince());
        }
        
        if (branch.getPostalCode() != null && !branch.getPostalCode().trim().isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(" ");
            fullAddress.append(branch.getPostalCode());
        }
        
        if (branch.getCountry() != null && !branch.getCountry().trim().isEmpty()) {
            if (fullAddress.length() > 0) fullAddress.append(", ");
            fullAddress.append(branch.getCountry());
        }
        
        return fullAddress.toString();
    }
}