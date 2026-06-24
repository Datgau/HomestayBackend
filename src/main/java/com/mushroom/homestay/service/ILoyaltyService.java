package com.mushroom.homestay.service;

import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.entity.Booking;
import com.mushroom.homestay.entity.LoyaltyTransaction;
import org.springframework.data.domain.Pageable;

public interface ILoyaltyService {
    void earnPoints(Booking booking);
    void usePoints(Booking booking, int pointsToUse);
    PageResponse<LoyaltyTransaction> getUserTransactions(Long userId, Pageable pageable);
    Integer getPointsValue();
}
