package com.easemybooking.inventoryservice.dto;

import com.easemybooking.inventoryservice.enums.WaitlistStatus;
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
public class WaitlistEntryResponse {
    private UUID id;
    private UUID slotId;
    private String placeId;
    private LocalDateTime slotStartTime;
    private LocalDateTime slotEndTime;
    private String userId;
    private Integer requestedQuantity;
    private Boolean allowPartial;
    private Integer allocatedQuantity;
    private UUID allocationHoldId;
    private WaitlistStatus status;
    private LocalDateTime createdAt;
    private BigDecimal pricePerReservation;
    private BigDecimal amountPaid;
    private BigDecimal finalAmount;
    private BigDecimal refundAmount;

    private UUID paymentId;
    private UUID bookingId;
}
