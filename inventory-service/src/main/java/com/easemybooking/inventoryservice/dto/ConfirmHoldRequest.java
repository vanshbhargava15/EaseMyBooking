package com.easemybooking.inventoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ConfirmHoldRequest {

    // Passed by Booking Service once payment succeeds.
    @NotBlank(message = "bookingId is required")
    private String bookingId;
}
