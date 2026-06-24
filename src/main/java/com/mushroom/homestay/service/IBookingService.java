package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.request.BookingRequest;
import com.mushroom.homestay.dto.response.BookingResponse;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.enums.BookingStatus;
import org.springframework.data.domain.Pageable;

public interface IBookingService {
    BookingResponse createBooking(Long userId, BookingRequest request);
    BookingResponse getBookingById(Long id, Long userId);
    BookingResponse cancelBooking(Long id, Long userId);
    BookingResponse updateBookingStatus(Long id, BookingStatus status);
    PageResponse<BookingResponse> getUserBookings(Long userId, Pageable pageable);
    PageResponse<BookingResponse> getAllBookings(Pageable pageable);
}
