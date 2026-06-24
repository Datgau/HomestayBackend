package com.mushroom.homestay.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "loyalty_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoyaltyTransaction extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id")
    private Booking booking;

    @Column(nullable = false)
    private Integer points;

    @Column(nullable = false, length = 50)
    private String type; // EARNED, USED, ADJUSTED

    @Column(length = 255)
    private String description;

    @Column(name = "balance_after", nullable = false)
    private Integer balanceAfter;
}
