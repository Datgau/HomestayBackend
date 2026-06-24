package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.request.RoomRequest;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.dto.response.RoomResponse;
import com.mushroom.homestay.entity.Branch;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.enums.RoomType;
import com.mushroom.homestay.exception.BusinessException;
import com.mushroom.homestay.exception.ResourceNotFoundException;
import com.mushroom.homestay.mapper.RoomMapper;
import com.mushroom.homestay.repository.IBranchRepository;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.service.IRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements IRoomService {

    private final IRoomRepository roomRepository;
    private final IBranchRepository branchRepository;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse createRoom(RoomRequest request) {
        if (roomRepository.existsByRoomNumber(request.getRoomNumber())) {
            throw new BusinessException("Room number already exists: " + request.getRoomNumber());
        }
        
        // Validate branch exists
        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + request.getBranchId()));
        
        Room room = roomMapper.toEntity(request);
        room.setBranch(branch);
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
        
        // Update branch if changed
        if (request.getBranchId() != null && !request.getBranchId().equals(room.getBranch().getId())) {
            Branch branch = branchRepository.findById(request.getBranchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + request.getBranchId()));
            room.setBranch(branch);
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

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoomResponse> getRoomsByBranch(Long branchId, Pageable pageable) {
        // Validate branch exists
        branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + branchId));
        
        Page<RoomResponse> page = roomRepository
                .findByBranchId(branchId, pageable)
                .map(roomMapper::toResponse);
        
        return toPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoomResponse> searchAvailableRoomsByBranch(Long branchId, LocalDate checkIn, LocalDate checkOut,
                                                                  Integer guests, RoomType roomType,
                                                                  BigDecimal minPrice, BigDecimal maxPrice,
                                                                  Pageable pageable) {
        // Validate branch exists
        branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found with ID: " + branchId));
        
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        BigDecimal min = minPrice != null ? minPrice : BigDecimal.ZERO;
        BigDecimal max = maxPrice != null ? maxPrice : BigDecimal.valueOf(Long.MAX_VALUE);

        Page<RoomResponse> page = roomRepository
                .searchAvailableRoomsByBranch(branchId, checkIn, checkOut, guests, roomType, min, max, pageable)
                .map(roomMapper::toResponse);

        return toPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoomResponse> searchAvailableRoomsByLocation(String location, LocalDate checkIn, LocalDate checkOut,
                                                                    Integer guests, Pageable pageable) {
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException("Check-out date must be after check-in date");
        }

        Page<RoomResponse> page = roomRepository
                .findAvailableRoomsByLocation(location, checkIn, checkOut, guests, pageable)
                .map(roomMapper::toResponse);

        return toPageResponse(page);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<RoomResponse> searchAvailableRoomsByTime(LocalDateTime checkIn, LocalDateTime checkOut,
                                                               Integer guests, RoomType roomType,
                                                               BigDecimal minPrice, BigDecimal maxPrice,
                                                               Pageable pageable) {
        if (!checkOut.isAfter(checkIn)) {
            throw new BusinessException("Check-out time must be after check-in time");
        }

        BigDecimal min = minPrice != null ? minPrice : BigDecimal.ZERO;
        BigDecimal max = maxPrice != null ? maxPrice : BigDecimal.valueOf(Long.MAX_VALUE);

        Page<RoomResponse> page = roomRepository
                .searchAvailableRoomsByTime(checkIn, checkOut, guests, roomType, min, max, pageable)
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
