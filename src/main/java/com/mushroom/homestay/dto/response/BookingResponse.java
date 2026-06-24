package com.mushroom.homestay.dto.response;

import com.mushroom.homestay.enums.BookingStatus;
import com.mushroom.homestay.enums.PaymentStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long id;
    private Long userId;
    private String userFullName;
    private Long roomId;
    private String roomName;
    private String roomNumber;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numGuests;
    private BigDecimal totalPrice;
    private BookingStatus status;
    private PaymentStatus paymentStatus;
    private String specialRequests;
    private Integer pointsEarned;
    private Integer pointsUsed;
    private LocalDateTime createdAt;
}
