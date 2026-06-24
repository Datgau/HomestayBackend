package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.request.ReviewRequest;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.ReviewResponse;
import org.springframework.data.domain.Pageable;

public interface IReviewService {
    ReviewResponse createReview(Long userId, ReviewRequest request);
    ReviewResponse deleteReview(Long id, Long userId);
    ReviewResponse toggleVisibility(Long id);
    PageResponse<ReviewResponse> getRoomReviews(Long roomId, Pageable pageable);
    PageResponse<ReviewResponse> getUserReviews(Long userId, Pageable pageable);
}
