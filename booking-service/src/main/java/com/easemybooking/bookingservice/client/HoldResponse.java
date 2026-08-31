package com.easemybooking.bookingservice.client;

import lombok.Data;
import java.util.UUID;

@Data
public class HoldResponse {
    private UUID id;
    private UUID slotId;
    private String userId;
    private Integer quantity;
    private String status;
    private String bookingId;
}
