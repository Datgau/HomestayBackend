package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.request.BookingRequest;
import com.mushroom.homestay.dto.response.BookingResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.entity.Booking;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.entity.User;
import com.mushroom.homestay.enums.BookingStatus;
import com.mushroom.homestay.exception.BusinessException;
import com.mushroom.homestay.exception.ResourceNotFoundException;
import com.mushroom.homestay.mapper.BookingMapper;
import com.mushroom.homestay.repository.IBookingRepository;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.repository.IUserRepository;
import com.mushroom.homestay.service.IBookingService;
import com.mushroom.homestay.service.ILoyaltyService;
import com.mushroom.homestay.websocket.BookingWebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements IBookingService {

    private final IBookingRepository bookingRepository;
    private final IUserRepository userRepository;
    private final IRoomRepository roomRepository;
    private final BookingMapper bookingMapper;
    private final ILoyaltyService loyaltyService;
    private final BookingWebSocketService bookingWebSocketService;

    @Override
    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.getRoomId()));

        if (room.getCapacity() < request.getNumGuests()) {
            throw new BusinessException("Room capacity exceeded. Max: " + room.getCapacity());
        }

        if (bookingRepository.existsConflictingBooking(room.getId(),
                request.getCheckInDate(), request.getCheckOutDate())) {
            throw new BusinessException("Room is not available for the selected dates");
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));

        // Deduct points discount (100 points = 10,000 VND)
        int pointsUsed = request.getPointsUsed() != null ? request.getPointsUsed() : 0;
        if (pointsUsed > 0) {
            BigDecimal discount = BigDecimal.valueOf(pointsUsed).multiply(BigDecimal.valueOf(100));
            totalPrice = totalPrice.subtract(discount).max(BigDecimal.ZERO);
        }

        Booking booking = Booking.builder()
                .user(user)
                .room(room)
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .numGuests(request.getNumGuests())
                .totalPrice(totalPrice)
                .specialRequests(request.getSpecialRequests())
                .build();

        booking = bookingRepository.save(booking);

        if (pointsUsed > 0) {
            loyaltyService.usePoints(booking, pointsUsed);
        }

        BookingResponse response = bookingMapper.toResponse(booking);
        bookingWebSocketService.notifyNewBooking(response);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(Long id, Long userId) {
        Booking booking = bookingRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));
        return bookingMapper.toResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(Long id, Long userId) {
        Booking booking = bookingRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));

        if (booking.getStatus() == BookingStatus.CHECKED_IN
                || booking.getStatus() == BookingStatus.CHECKED_OUT) {
            throw new BusinessException("Cannot cancel a booking that is already checked in or completed");
        }

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BusinessException("Booking is already cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        booking = bookingRepository.save(booking);

        BookingResponse response = bookingMapper.toResponse(booking);
        bookingWebSocketService.notifyBookingStatusChange(response);

        return response;
    }

    @Override
    @Transactional
    public BookingResponse updateBookingStatus(Long id, BookingStatus status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));

        booking.setStatus(status);

        // Earn points when checked out
        if (status == BookingStatus.CHECKED_OUT) {
            loyaltyService.earnPoints(booking);
        }

        booking = bookingRepository.save(booking);

        BookingResponse response = bookingMapper.toResponse(booking);
        bookingWebSocketService.notifyBookingStatusChange(response);

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getUserBookings(Long userId, Pageable pageable) {
        return toPageResponse(bookingRepository.findByUserId(userId, pageable)
                .map(bookingMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> getAllBookings(Pageable pageable) {
        return toPageResponse(bookingRepository.findAll(pageable)
                .map(bookingMapper::toResponse));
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
