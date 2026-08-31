package com.easemybooking.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AvailabilityResponse {
    private UUID slotId;
    private Integer totalCapacity;
    private Integer bookedCount;
    private Integer heldCount;
    private Integer availableCount;
    private boolean soldOut;
}
