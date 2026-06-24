package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.request.UpdateProfileRequest;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface IUserService {
    UserResponse getProfile(Long userId);
    UserResponse updateProfile(Long userId, UpdateProfileRequest request);
    PageResponse<UserResponse> getAllUsers(Pageable pageable);
    UserResponse toggleUserStatus(Long userId);
}
