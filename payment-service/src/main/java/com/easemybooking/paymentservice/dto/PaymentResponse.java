package com.easemybooking.paymentservice.dto;

import com.easemybooking.paymentservice.entity.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class PaymentResponse {
    private UUID paymentId;
    private UUID bookingId;
    private BigDecimal amount;
    private BigDecimal refundedAmount;
    private String paymentMethod;
    private PaymentStatus status;
    private Object booking;
    private LocalDateTime createdAt;
    private Long confirmedByAdminUserId; // null unless confirmed via the admin path
}
