package com.easemybooking.inventoryservice.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaitlistBookingAllocationRequest {
    private UUID holdId;
    private Integer quantity;
    private BigDecimal finalAmount;
}
