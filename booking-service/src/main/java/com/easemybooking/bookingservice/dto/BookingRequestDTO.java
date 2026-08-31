package com.easemybooking.bookingservice.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingRequestDTO {
    @NotNull(message = "Place ID is required")
    @NotNull(message = "Visit date is required")
    @FutureOrPresent(message = "Visit date cannot be in the past")
    private LocalDate visitDate;

    private UUID placeId;

    @NotNull(message = "Slot ID is required")
    private UUID slotId;

    @NotNull(message = "Number of adults is required")
    @Min(value = 0, message = "Number of adults cannot be negative")
    private Integer numberOfAdults;

    @NotNull(message = "Number of children is required")
    @Min(value = 0, message = "Number of children cannot be negative")
    private Integer numberOfChildren;

    @NotNull(message = "Number of senior citizens is required")
    @Min(value = 0, message = "Number of senior citizens cannot be negative")
    private Integer numberOfSeniorCitizens;
}
