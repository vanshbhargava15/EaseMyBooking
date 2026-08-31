package com.easemybooking.bookingservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@FeignClient(name = "inventoryservice")
public interface InventoryServiceClient {

    @PostMapping("/slots/{slotId}/hold")
    HoldResponse createHold(@PathVariable("slotId") UUID slotId, @RequestBody HoldCreateRequest request);

    @PostMapping("/holds/{holdId}/confirm")
    HoldResponse confirmHold(@PathVariable("holdId") UUID holdId, @RequestBody ConfirmHoldRequest request);

    @PostMapping("/holds/{holdId}/release")
    void releaseHold(@PathVariable("holdId") UUID holdId);

    @PostMapping("/holds/{holdId}/cancel")
    void cancelConfirmedHold(@PathVariable("holdId") UUID holdId);

    @GetMapping("/slots/{slotId}")
    SlotRemoteResponse getSlotById(@PathVariable("slotId") UUID slotId);
}
