package com.easemybooking.inventoryservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@FeignClient(name = "paymentservice")
public interface PaymentServiceClient {

    @PostMapping("/api/payments/internal/payments/{paymentId}/refund")
    void refund(
            @RequestHeader("X-Internal-Secret") String internalSecret,
            @PathVariable("paymentId") UUID paymentId,
            @RequestParam("amount") BigDecimal amount);
}
