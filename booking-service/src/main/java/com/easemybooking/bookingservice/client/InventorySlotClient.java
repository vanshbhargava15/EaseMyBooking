//package com.easemybooking.bookingservice.client;
//
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.PathVariable;
//import java.util.UUID;
//
//@FeignClient(name = "inventoryservice")
//public interface InventorySlotClient {
//    @GetMapping("/slots/{slotId}")
//    SlotRemoteResponse getSlotById(@PathVariable("slotId") UUID slotId);
//}
