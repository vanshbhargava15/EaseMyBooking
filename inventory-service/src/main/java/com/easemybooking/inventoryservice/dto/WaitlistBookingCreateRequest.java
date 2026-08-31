package com.easemybooking.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaitlistBookingCreateRequest {

    private Long userId;

    private UUID waitlistEntryId;

    private UUID placeId;

    private UUID slotId;

    private LocalDate visitDate;

    private Integer quantity;

    private BigDecimal amount;
}