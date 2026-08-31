package com.easemybooking.inventoryservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WaitlistDecisionRequest {

    // true = accept the offered (partial) allocation
    // false = decline -- the offered quantity falls through to the next
    //         person in the queue
    @NotNull(message = "accept is required")
    private Boolean accept;
}
