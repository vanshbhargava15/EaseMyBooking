package com.easemybooking.inventoryservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WaitlistJoinRequest {

    @NotNull(message = "requestedQuantity is required")
    @Min(value = 1, message = "requestedQuantity must be at least 1")
    private Integer requestedQuantity;

    @NotNull(message = "allowPartial is required")
    private Boolean allowPartial;
}
