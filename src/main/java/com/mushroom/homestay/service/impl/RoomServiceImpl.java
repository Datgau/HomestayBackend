package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.request.RoomRequest;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.RoomResponse;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.enums.RoomType;
import com.mushroom.homestay.exception.BusinessException;
import com.mushroom.homestay.exception.ResourceNotFoundException;
import com.mushroom.homestay.mapper.RoomMapper;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.service.IRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements IRoomService {

    private final IRoomRepository roomRepository;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new BusinessException("Room number already exists: " + request.getRoomNumber());
        }
        Room room = roomMapper.toEntity(request);
        return roomMapper.toResponse(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponse updateRoom(Long id, RoomRequest request) {
        Room room = findRoomById(id);
        if (!room.getRoomNumber().equals(request.getRoomNumber())
                && roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new BusinessException("Room number already exists: " + request.getRoomNumber());
        }
        roomMapper.updateFromRequest(request, room);
        return roomMapper.toResponse(roomRepository.save(room));
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room room = findRoomById(id);
        roomRepository.delete(room);
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse getRoomById(Long id) {
        return roomMapper.toResponse(findRoomById(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoomResponse> getAllRooms(Pageable pageable) {
        return toPageResponse(roomRepository.findAll(pageable).map(roomMapper::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoomResponse> searchAvailableRooms(LocalDate checkIn, LocalDate checkOut,
                                                            Integer guests, RoomType roomType,
                                                            BigDecimal minPrice, BigDecimal maxPrice,
                                                            Pageable pageable) {
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        BigDecimal min = minPrice != null ? minPrice : BigDecimal.ZERO;
        BigDecimal max = maxPrice != null ? maxPrice : BigDecimal.valueOf(Long.MAX_VALUE);

        Page<RoomResponse> page = roomRepository
                .searchAvailableRooms(checkIn, checkOut, guests, roomType, min, max, pageable)
                .map(roomMapper::toResponse);

        return toPageResponse(page);
    }

    private Room findRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", id));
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
