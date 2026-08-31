package com.easemybooking.inventoryservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HoldCreateRequest {

    // userId now comes from the authenticated JWT principal (see
    // InventoryController.createHold), not the client -- this field is
    // intentionally gone.

    @NotNull(message = "quantity is required")
    @Min(value = 1, message = "quantity must be at least 1")
    private Integer quantity;
}
