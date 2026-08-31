package com.easemybooking.bookingservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SlotDetailsResponseDTO {
    private UUID slotId;
    private UUID placeId;
    private LocalTime startTime;
    private LocalDateTime slotStartDateTime;
    private LocalTime endTime;
    private Integer totalCapacity;
    private Integer bookedCount;
}
