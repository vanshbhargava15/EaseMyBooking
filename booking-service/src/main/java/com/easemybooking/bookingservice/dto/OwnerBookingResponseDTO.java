package com.easemybooking.bookingservice.dto;

import com.easemybooking.bookingservice.entity.BookingStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class OwnerBookingResponseDTO {

    private UUID bookingId;

    private Long userId;

    private UUID placeId;

    private UUID slotId;

    private LocalDate visitDate;

    private LocalDateTime slotStartTime;

    private LocalDateTime slotEndTime;

    private Integer numberOfAdults;

    private Integer numberOfChildren;

    private Integer numberOfSeniorCitizens;

    private BigDecimal totalAmount;

    private BookingStatus bookingStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}