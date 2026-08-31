package com.easemybooking.inventoryservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SlotCreateRequest {

    @NotNull(message = "startTime is required")
    @Future(message = "startTime must be in the future")
    private LocalDateTime startTime;

    @NotNull(message = "endTime is required")
    private LocalDateTime endTime;

    @NotNull(message = "totalCapacity is required")
    @Min(value = 1, message = "totalCapacity must be at least 1")
    private Integer totalCapacity;

    private LocalDateTime waitlistCutoffAt;

    @DecimalMin(value = "0.0", inclusive = true,
            message = "waitlistPricePerReservation cannot be negative")
    private BigDecimal waitlistPricePerReservation;
}
