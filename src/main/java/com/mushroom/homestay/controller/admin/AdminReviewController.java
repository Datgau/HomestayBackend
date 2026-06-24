package com.mushroom.homestay.controller.admin;

import com.mushroom.homestay.dto.response.ApiResponse;
import com.mushroom.homestay.dto.response.ReviewResponse;
import com.mushroom.homestay.service.IReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/reviews")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminReviewController {

    private final IReviewService reviewService;

    @PutMapping("/{id}/toggle-visibility")
    public ResponseEntity<ApiResponse<ReviewResponse>> toggleReviewVisibility(@PathVariable Long id) {
        ReviewResponse review = reviewService.toggleVisibility(id);
        return ResponseEntity.ok(ApiResponse.success("Review visibility updated successfully", review));
    }
}