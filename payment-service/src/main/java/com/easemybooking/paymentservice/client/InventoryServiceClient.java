package com.easemybooking.paymentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "inventoryservice")
public interface InventoryServiceClient {

    @PatchMapping("/internal/waitlist/{waitlistEntryId}/payment-success")
    void paymentSuccess(
            @RequestHeader("X-Internal-Secret") String internalSecret,
            @PathVariable("waitlistEntryId") UUID waitlistEntryId,
            @RequestParam("paymentId") UUID paymentId,
            @RequestParam("amount") BigDecimal amount);

    @PatchMapping("/internal/waitlist/{waitlistEntryId}/payment-failed")
    void paymentFailed(
            @RequestHeader("X-Internal-Secret") String internalSecret,
            @PathVariable("waitlistEntryId") UUID waitlistEntryId);
}
