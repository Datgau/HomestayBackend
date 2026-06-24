package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.dto.response.DashboardResponse;
import com.mushroom.homestay.enums.BookingStatus;
import com.mushroom.homestay.repository.IBookingRepository;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.repository.IUserRepository;
import com.mushroom.homestay.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final IUserRepository userRepository;
    private final IRoomRepository roomRepository;
    private final IBookingRepository bookingRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardStats() {
        long totalUsers = userRepository.count();
        long totalRooms = roomRepository.count();
        long totalBookings = bookingRepository.count();
        long pendingBookings = bookingRepository.countByStatus(BookingStatus.PENDING);
        long confirmedBookings = bookingRepository.countByStatus(BookingStatus.CONFIRMED);
        BigDecimal totalRevenue = bookingRepository.getTotalRevenue();

        return DashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalRooms(totalRooms)
                .totalBookings(totalBookings)
                .pendingBookings(pendingBookings)
                .confirmedBookings(confirmedBookings)
                .totalRevenue(totalRevenue != null ? totalRevenue : BigDecimal.ZERO)
                .build();
    }
}