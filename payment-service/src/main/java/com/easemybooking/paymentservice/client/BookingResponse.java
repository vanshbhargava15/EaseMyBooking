package com.easemybooking.paymentservice.client;

import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class BookingResponse {
    private UUID bookingId;
    private UUID placeId;
    private BigDecimal totalAmount;
    private String bookingStatus;
    // Needed so an admin-confirmed Payment record is attributed to the
    // traveller who owns the booking, not the admin who confirmed it.
    private Long userId;
    private Boolean waitlistBooking;
    private UUID waitlistEntryId;
}
