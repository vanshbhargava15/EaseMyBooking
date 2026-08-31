package com.easemybooking.inventoryservice.client;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class BookingResponse {
    private UUID bookingId;
    private UUID placeId;
    private UUID slotId;
    private UUID holdId;
    private BigDecimal totalAmount;
    private String bookingStatus;
    private Long userId;
    private Boolean waitlistBooking;
    private UUID waitlistEntryId;
}
