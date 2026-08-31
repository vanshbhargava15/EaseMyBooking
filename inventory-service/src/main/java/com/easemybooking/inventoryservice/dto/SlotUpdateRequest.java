package com.easemybooking.inventoryservice.dto;

import com.easemybooking.inventoryservice.enums.SlotStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SlotUpdateRequest {

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Min(value = 1, message = "totalCapacity must be at least 1")
    private Integer totalCapacity;

    private SlotStatus status;
    private LocalDateTime waitlistCutoffAt;

    @DecimalMin(value = "0.0", inclusive = true,
            message = "waitlistPricePerReservation cannot be negative")
    private BigDecimal waitlistPricePerReservation;
}
