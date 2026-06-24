package com.mushroom.homestay.controller.client;

import com.mushroom.homestay.dto.request.UpdateProfileRequest;
import com.mushroom.homestay.dto.response.ApiResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.UserResponse;
import com.mushroom.homestay.entity.LoyaltyTransaction;
import com.mushroom.homestay.service.ILoyaltyService;
import com.mushroom.homestay.service.IUserService;
import com.mushroom.homestay.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/client/profile")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
public class ClientUserController {

    private final IUserService userService;
    private final ILoyaltyService loyaltyService;
    private final SecurityUtils securityUtils;

    @GetMapping
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        Long userId = securityUtils.getCurrentUserId();
        UserResponse user = userService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(user));
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        Long userId = securityUtils.getCurrentUserId();
        UserResponse user = userService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", user));
    }

    @GetMapping("/loyalty-transactions")
    public ResponseEntity<ApiResponse<PageResponse<LoyaltyTransaction>>> getLoyaltyTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Long userId = securityUtils.getCurrentUserId();
        PageResponse<LoyaltyTransaction> transactions = loyaltyService.getUserTransactions(userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
}