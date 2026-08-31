package com.easemybooking.inventoryservice.dto;

import com.easemybooking.inventoryservice.enums.SlotStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SlotResponse {

    private UUID id;
    private String placeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalCapacity;
    private Integer bookedCount;
    private Integer heldCount;
    private Integer waitlistAvailableCount;
    private Integer availableCount;
    private BigDecimal waitlistPricePerReservation;
    private SlotStatus status;
    private LocalDateTime waitlistCutoffAt;
    private Boolean waitlistProcessed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
