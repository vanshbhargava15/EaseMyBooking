package com.easemybooking.bookingservice.dto;

import com.easemybooking.bookingservice.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDTO {
    private UUID bookingId;

    private UUID placeId;

    private LocalDate visitDate;

    private UUID slotId;

    private UUID holdId;

    private BookingStatus bookingStatus;

    private BigDecimal totalAmount;

    private Integer numberOfAdults;

    private Integer numberOfChildren;

    private Integer numberOfSeniorCitizens;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime paymentExpiresAt;

    private Long userId;

    private Boolean waitlistBooking;
    private UUID waitlistEntryId;
}
