package com.easemybooking.inventoryservice.dto;

import com.easemybooking.inventoryservice.enums.HoldStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HoldResponse {
    private UUID id;
    private UUID slotId;
    private String userId;
    private Integer quantity;
    private HoldStatus status;
    private String bookingId;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt;
}
