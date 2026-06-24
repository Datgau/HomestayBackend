package com.mushroom.homestay.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class DashboardResponse {
    private long totalUsers;
    private long totalRooms;
    private long totalBookings;
    private long pendingBookings;
    private long confirmedBookings;
    private BigDecimal totalRevenue;
}
