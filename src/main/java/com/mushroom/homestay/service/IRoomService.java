package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.request.RoomRequest;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.RoomResponse;
import com.mushroom.homestay.enums.RoomType;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public interface IRoomService {
    RoomResponse createRoom(RoomRequest request);
    RoomResponse updateRoom(Long id, RoomRequest request);
    void deleteRoom(Long id);
    RoomResponse getRoomById(Long id);
    PageResponse<RoomResponse> getAllRooms(Pageable pageable);
    PageResponse<RoomResponse> searchAvailableRooms(LocalDate checkIn, LocalDate checkOut,
                                                     Integer guests, RoomType roomType,
                                                     BigDecimal minPrice, BigDecimal maxPrice,
                                                     Pageable pageable);
    
    // Time-based search (for hourly bookings)
    PageResponse<RoomResponse> searchAvailableRoomsByTime(LocalDateTime checkIn, LocalDateTime checkOut,
                                                         Integer guests, RoomType roomType,
                                                         BigDecimal minPrice, BigDecimal maxPrice,
                                                         Pageable pageable);
    
    // Branch-related methods
    PageResponse<RoomResponse> getRoomsByBranch(Long branchId, Pageable pageable);
    PageResponse<RoomResponse> searchAvailableRoomsByBranch(Long branchId, LocalDate checkIn, LocalDate checkOut,
                                                           Integer guests, RoomType roomType,
                                                           BigDecimal minPrice, BigDecimal maxPrice,
                                                           Pageable pageable);
    PageResponse<RoomResponse> searchAvailableRoomsByLocation(String location, LocalDate checkIn, LocalDate checkOut,
                                                             Integer guests, Pageable pageable);
}
