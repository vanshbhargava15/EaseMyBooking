package com.easemybooking.bookingservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaitlistBookingRequestDTO {

    private Long userId;

    @NotNull
    private UUID waitlistEntryId;

    @NotNull
    private UUID placeId;

    @NotNull
    private UUID slotId;

    @NotNull
    private LocalDate visitDate;

    @NotNull
    @Min(1)
    private Integer quantity;

    @NotNull
    private BigDecimal amount;
}