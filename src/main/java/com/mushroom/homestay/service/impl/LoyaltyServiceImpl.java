package com.mushroom.homestay.service.impl;

import com.mushroom.homestay.config.MushroomHomestayProperties;
import com.mushroom.homestay.dto.response.PageResponse;
import com.mushroom.homestay.entity.Booking;
import com.mushroom.homestay.entity.LoyaltyTransaction;
import com.mushroom.homestay.entity.User;
import com.mushroom.homestay.exception.BusinessException;
import com.mushroom.homestay.repository.ILoyaltyTransactionRepository;
import com.mushroom.homestay.repository.IUserRepository;
import com.mushroom.homestay.service.ILoyaltyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class LoyaltyServiceImpl implements ILoyaltyService {

    private final IUserRepository userRepository;
    private final ILoyaltyTransactionRepository loyaltyTransactionRepository;
    private final MushroomHomestayProperties properties;

    @Override
    @Transactional
    public void earnPoints(Booking booking) {
        BigDecimal pointsRate = BigDecimal.valueOf(properties.getLoyalty().getPointsRate());
        int pointsEarned = booking.getTotalPrice()
                .divide(pointsRate, 0, java.math.RoundingMode.DOWN)
                .intValue();

        if (pointsEarned <= 0) return;

        User user = booking.getUser();
        user.setLoyaltyPoints(user.getLoyaltyPoints() + pointsEarned);
        userRepository.save(user);

        booking.setPointsEarned(pointsEarned);

        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
                .user(user)
                .booking(booking)
                .points(pointsEarned)
                .type("EARNED")
                .description("Points earned from booking #" + booking.getId())
                .balanceAfter(user.getLoyaltyPoints())
                .build();

        loyaltyTransactionRepository.save(transaction);
    }

    @Override
    @Transactional
    public void usePoints(Booking booking, int pointsToUse) {
        if (pointsToUse <= 0) return;

        User user = booking.getUser();
        if (user.getLoyaltyPoints() < pointsToUse) {
            throw new BusinessException("Insufficient loyalty points");
        }

        user.setLoyaltyPoints(user.getLoyaltyPoints() - pointsToUse);
        userRepository.save(user);

        booking.setPointsUsed(pointsToUse);

        LoyaltyTransaction transaction = LoyaltyTransaction.builder()
                .user(user)
                .booking(booking)
                .points(-pointsToUse)
                .type("USED")
                .description("Points used for booking #" + booking.getId())
                .balanceAfter(user.getLoyaltyPoints())
                .build();

        loyaltyTransactionRepository.save(transaction);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LoyaltyTransaction> getUserTransactions(Long userId, Pageable pageable) {
        Page<LoyaltyTransaction> page = loyaltyTransactionRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return PageResponse.<LoyaltyTransaction>builder()
                .content(page.getContent())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    public Integer getPointsValue() {
        return properties.getLoyalty().getPointsValue();
    }
}
