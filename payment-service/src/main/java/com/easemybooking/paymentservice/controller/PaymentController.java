package com.easemybooking.paymentservice.controller;

import com.easemybooking.paymentservice.dto.PaymentRequest;
import com.easemybooking.paymentservice.dto.PaymentResponse;
import com.easemybooking.paymentservice.dto.RevenueResponse;
import com.easemybooking.paymentservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    public ResponseEntity<PaymentResponse> pay(
            Authentication authentication,
            @Valid @RequestBody PaymentRequest request) {
        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(paymentService.pay(userId, request));
    }

    @GetMapping("/revenue/{placeId}")
    @PreAuthorize("hasAnyRole('OWNER','ADMIN')")
    public ResponseEntity<RevenueResponse> getRevenue(@PathVariable UUID placeId) {
        return ResponseEntity.ok(paymentService.getPlaceRevenue(placeId));
    }

    @PostMapping("/internal/payments/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> refund(
            @PathVariable UUID paymentId,
            @RequestParam BigDecimal amount) {
        paymentService.refund(paymentId, amount);
        return ResponseEntity.noContent().build();
    }
}
