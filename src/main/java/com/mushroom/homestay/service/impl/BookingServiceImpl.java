package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.request.BookingRequest;
import com.mushroom.homestay.dto.response.BookingResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.entity.Booking;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.entity.User;
import com.mushroom.homestay.enums.BookingStatus;
import com.mushroom.homestay.enums.BookingType;
import com.mushroom.homestay.exception.BusinessException;
import com.mushroom.homestay.exception.ResourceNotFoundException;
import com.mushroom.homestay.mapper.BookingMapper;
import com.mushroom.homestay.repository.IBookingRepository;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.repository.IUserRepository;
import com.mushroom.homestay.service.IBookingService;
import com.mushroom.homestay.service.ILoyaltyService;
import com.mushroom.homestay.validator.BookingTimeValidator;
import com.mushroom.homestay.websocket.BookingWebSocketService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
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
    private final BookingTimeValidator bookingTimeValidator;

    @Override
    @Transactional
    public BookingResponse createBooking(Long userId, BookingRequest request) {
        // Validate booking time requirements
        bookingTimeValidator.validateBookingTime(request);
        
        // Optional: Validate business hours
        // bookingTimeValidator.validateBusinessHours(request.getCheckInTime(), request.getCheckOutTime());

        // Also validate the old date fields for backward compatibility
        if (request.getCheckInDate() != null && request.getCheckOutDate() != null) {
            if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
                throw new BusinessException("Check-out date must be after check-in date");
            }
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.getRoomId()));

        if (room.getCapacity() < request.getNumGuests()) {
            throw new BusinessException("Room capacity exceeded. Max: " + room.getCapacity());
        }

        // Check for conflicting bookings using time-based overlap
        if (bookingRepository.existsConflictingBookingByTime(room.getId(),
                request.getCheckInTime(), request.getCheckOutTime())) {
            throw new BusinessException("Room is not available for the selected time slot");
        }

        // Calculate duration and price based on booking type
        Duration duration = Duration.between(request.getCheckInTime(), request.getCheckOutTime());
        BigDecimal totalPrice = calculateTotalPrice(room, request, duration);

        // Deduct points discount (configurable points value)
        int pointsUsed = request.getPointsUsed() != null ? request.getPointsUsed() : 0;
        if (pointsUsed > 0) {
            Integer pointsValue = loyaltyService.getPointsValue();
            BigDecimal discount = BigDecimal.valueOf(pointsUsed * pointsValue);
            totalPrice = totalPrice.subtract(discount).max(BigDecimal.ZERO);
        }

        Booking booking = Booking.builder()
                .user(user)
                .room(room)
                .checkInDate(request.getCheckInDate() != null ? request.getCheckInDate() : request.getCheckInTime().toLocalDate())
                .checkOutDate(request.getCheckOutDate() != null ? request.getCheckOutDate() : request.getCheckOutTime().toLocalDate())
                .checkInTime(request.getCheckInTime())
                .checkOutTime(request.getCheckOutTime())
                .numGuests(request.getNumGuests())
                .bookingType(request.getBookingType())
                .totalPrice(totalPrice)
                .specialRequests(request.getSpecialRequests())
                .pointsUsed(pointsUsed)
                .build();

        booking = bookingRepository.save(booking);

        if (pointsUsed > 0) {
            loyaltyService.usePoints(booking, pointsUsed);
        }

        BookingResponse response = bookingMapper.toResponse(booking);
        bookingWebSocketService.notifyNewBooking(response);

        return response;
    }

    /**
     * Tính tổng giá dựa trên loại booking và thời gian
     */
    private BigDecimal calculateTotalPrice(Room room, BookingRequest request, Duration duration) {
        BookingType bookingType = request.getBookingType();
        
        if (bookingType == BookingType.HOURLY) {
            return calculateHourlyPrice(room, duration);
        } else if (bookingType == BookingType.MULTI_DAY) {
            return calculateMultiDayPrice(room, duration);
        } else {
            throw new BusinessException("Invalid booking type");
        }
    }

    /**
     * Tính giá cho booking theo giờ
     */
    private BigDecimal calculateHourlyPrice(Room room, Duration duration) {
        long hours = duration.toHours();
        
        // Sử dụng pricePerHour nếu có, nếu không thì tính từ pricePerNight
        BigDecimal pricePerHour;
        if (room.getPricePerHour() != null) {
            pricePerHour = room.getPricePerHour();
        } else {
            // Fallback: tính từ giá per night (chia cho 24 giờ)
            pricePerHour = room.getPricePerNight()
                    .divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);
        }
        
        return pricePerHour.multiply(BigDecimal.valueOf(hours));
    }

    /**
     * Tính giá cho booking nhiều ngày
     */
    private BigDecimal calculateMultiDayPrice(Room room, Duration duration) {
        long totalHours = duration.toHours();
        long days = totalHours / 24;
        long remainingHours = totalHours % 24;
        
        BigDecimal totalPrice = BigDecimal.ZERO;
        
        // Tính giá cho số ngày đầy đủ
        if (days > 0) {
            totalPrice = totalPrice.add(
                room.getPricePerNight().multiply(BigDecimal.valueOf(days))
            );
        }
        
        // Tính giá cho giờ lẻ còn lại (nếu có)
        if (remainingHours > 0) {
            BigDecimal pricePerHour;
            if (room.getPricePerHour() != null) {
                pricePerHour = room.getPricePerHour();
            } else {
                pricePerHour = room.getPricePerNight()
                        .divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);
            }
            totalPrice = totalPrice.add(
                pricePerHour.multiply(BigDecimal.valueOf(remainingHours))
            );
        }
        
        return totalPrice;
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
