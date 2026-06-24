package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.request.ReviewRequest;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.ReviewResponse;
import com.mushroom.homestay.entity.Booking;
import com.mushroom.homestay.entity.Review;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.entity.User;
import com.mushroom.homestay.enums.BookingStatus;
import com.mushroom.homestay.exception.BusinessException;
import com.mushroom.homestay.exception.ResourceNotFoundException;
import com.mushroom.homestay.mapper.ReviewMapper;
import com.mushroom.homestay.repository.IBookingRepository;
import com.mushroom.homestay.repository.IReviewRepository;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.repository.IUserRepository;
import com.mushroom.homestay.service.IReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements IReviewService {

    private final IReviewRepository reviewRepository;
    private final IBookingRepository bookingRepository;
    private final IUserRepository userRepository;
    private final IRoomRepository roomRepository;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ReviewResponse createReview(Long userId, ReviewRequest request) {
        Booking booking = bookingRepository.findByIdAndUserId(request.getBookingId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", request.getBookingId()));

        if (booking.getStatus() != BookingStatus.CHECKED_OUT) {
            throw new BusinessException("You can only review after check-out");
        }

        if (reviewRepository.existsByBookingId(booking.getId())) {
            throw new BusinessException("You have already reviewed this booking");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Review review = Review.builder()
                .user(user)
                .room(booking.getRoom())
                .booking(booking)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        review = reviewRepository.save(review);
        updateRoomRating(booking.getRoom());

        return reviewMapper.toResponse(review);
    }

    @Override
    @Transactional
    public ReviewResponse deleteReview(Long id, Long userId) {
        Review review = reviewRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Review", id));

        Room room = review.getRoom();
        reviewRepository.delete(review);
        updateRoomRating(room);

        return reviewMapper.toResponse(review);
    }

    @Override
    @Transactional
    public ReviewResponse toggleVisibility(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", id));
        review.setIsVisible(!review.getIsVisible());
        review = reviewRepository.save(review);
        updateRoomRating(review.getRoom());
        return reviewMapper.toResponse(review);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getRoomReviews(Long roomId, Pageable pageable) {
        return toPageResponse(reviewRepository
                .findByRoomIdAndIsVisible(roomId, true, pageable)
                .map(reviewMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> getUserReviews(Long userId, Pageable pageable) {
        return toPageResponse(reviewRepository.findByUserId(userId, pageable)
                .map(reviewMapper::toResponse));
    }

    private void updateRoomRating(Room room) {
        Double avg = reviewRepository.calculateAverageRating(room.getId());
        long count = reviewRepository.countVisibleByRoomId(room.getId());
        room.setAverageRating(avg != null ? avg : 0.0);
        room.setTotalReviews((int) count);
        roomRepository.save(room);
    }

    private <T> PageResponse<T> toPageResponse(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
