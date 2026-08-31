package com.easemybooking.paymentservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class PaymentRequest {
    @NotNull
    private UUID bookingId;

    @NotBlank
    private String paymentMethod;

    @NotNull
    private BigDecimal totalAmount;
}
