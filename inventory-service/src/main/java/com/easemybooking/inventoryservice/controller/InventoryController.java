package com.easemybooking.inventoryservice.controller;

import com.easemybooking.inventoryservice.dto.*;
import com.easemybooking.inventoryservice.security.AuthenticatedUser;
import com.easemybooking.inventoryservice.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/places/{placeId}/slots")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<SlotResponse> createSlot(
            @PathVariable String placeId,
            @Valid @RequestBody SlotCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.createSlot(placeId, request, owner));
    }

    @GetMapping("/places/{placeId}/slots")
    public ResponseEntity<List<SlotResponse>> getSlotsForPlace(
            @PathVariable String placeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(
                inventoryService.getSlotsForPlaceOnDate(placeId, date));
    }

    @GetMapping("/slots/{slotId}")
    public ResponseEntity<SlotResponse> getSlot(@PathVariable UUID slotId) {
        return ResponseEntity.ok(inventoryService.getSlotById(slotId));
    }

    @GetMapping("/slots/{slotId}/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable UUID slotId) {
        return ResponseEntity.ok(inventoryService.getAvailability(slotId));
    }

    @PutMapping("/slots/{slotId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<SlotResponse> updateSlot(
            @PathVariable UUID slotId,
            @Valid @RequestBody SlotUpdateRequest request,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        return ResponseEntity.ok(
                inventoryService.updateSlot(slotId, request, owner));
    }

    @DeleteMapping("/slots/{slotId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<Void> deleteSlot(
            @PathVariable UUID slotId,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        inventoryService.deleteSlot(slotId, owner);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/slots/{slotId}/hold")
    public ResponseEntity<HoldResponse> createHold(
            @PathVariable UUID slotId,
            @Valid @RequestBody HoldCreateRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.createHold(slotId, request, user));
    }

    @PostMapping("/holds/{holdId}/confirm")
    public ResponseEntity<HoldResponse> confirmHold(
            @PathVariable UUID holdId,
            @Valid @RequestBody ConfirmHoldRequest request) {
        return ResponseEntity.ok(
                inventoryService.confirmHold(holdId, request));
    }

    @PostMapping("/holds/{holdId}/release")
    public ResponseEntity<Void> releaseHold(@PathVariable UUID holdId) {
        inventoryService.releaseHold(holdId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/holds/{holdId}/cancel")
    public ResponseEntity<Void> cancelConfirmedHold(
            @PathVariable UUID holdId) {
        inventoryService.cancelConfirmedHold(holdId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/slots/{slotId}/waitlist")
    @PreAuthorize("hasRole('TRAVELLER')")
    public ResponseEntity<WaitlistEntryResponse> joinWaitlist(
            @PathVariable UUID slotId,
            @Valid @RequestBody WaitlistJoinRequest request,
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.joinWaitlist(slotId, request, user));
    }

    @GetMapping("/waitlist/me")
    @PreAuthorize("hasRole('TRAVELLER')")
    public ResponseEntity<List<WaitlistEntryResponse>> getMyWaitlist(
            @AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(inventoryService.getMyWaitlist(user));
    }

    @PostMapping("/slots/{slotId}/waitlist/process")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<SlotResponse> processWaitlist(
            @PathVariable UUID slotId,
            @AuthenticationPrincipal AuthenticatedUser owner) {
        inventoryService.processWaitlistBatch(slotId, owner);
        return ResponseEntity.ok(inventoryService.getSlotById(slotId));
    }

    @PatchMapping("/internal/waitlist/{waitlistEntryId}/payment-success")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> waitlistPaymentSuccess(
            @PathVariable UUID waitlistEntryId,
            @RequestParam UUID paymentId,
            @RequestParam BigDecimal amount) {
        inventoryService.markWaitlistPaymentSuccessful(waitlistEntryId, paymentId, amount);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/internal/waitlist/{waitlistEntryId}/payment-failed")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> waitlistPaymentFailed(
            @PathVariable UUID waitlistEntryId) {
        inventoryService.markWaitlistPaymentFailed(waitlistEntryId);
        return ResponseEntity.noContent().build();
    }
}
