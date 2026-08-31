package com.easemybooking.bookingservice.client;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class SlotRemoteResponse {
    private UUID id;
    private String placeId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer totalCapacity;
    private Integer bookedCount;
    private Integer heldCount;
    private Integer availableCount;
    private String status;
}
