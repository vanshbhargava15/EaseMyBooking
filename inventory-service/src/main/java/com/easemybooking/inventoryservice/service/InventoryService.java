package com.easemybooking.inventoryservice.service;

import com.easemybooking.inventoryservice.dto.*;
import com.easemybooking.inventoryservice.security.AuthenticatedUser;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface InventoryService {

    SlotResponse createSlot(String placeId, SlotCreateRequest request, AuthenticatedUser owner);
    SlotResponse getSlotById(UUID slotId);
    List<SlotResponse> getSlotsForPlaceOnDate(String placeId, LocalDate date);
    SlotResponse updateSlot(UUID slotId, SlotUpdateRequest request, AuthenticatedUser owner);
    void deleteSlot(UUID slotId, AuthenticatedUser owner);
    AvailabilityResponse getAvailability(UUID slotId);

    HoldResponse createHold(UUID slotId, HoldCreateRequest request, AuthenticatedUser user);
    HoldResponse confirmHold(UUID holdId, ConfirmHoldRequest request);
    void releaseHold(UUID holdId);
    void cancelConfirmedHold(UUID holdId);

    WaitlistEntryResponse joinWaitlist(UUID slotId, WaitlistJoinRequest request, AuthenticatedUser user);
    List<WaitlistEntryResponse> getMyWaitlist(AuthenticatedUser user);
    void processWaitlistBatch(UUID slotId, AuthenticatedUser owner);

    void markWaitlistPaymentSuccessful(UUID waitlistEntryId, UUID paymentId, BigDecimal amount);
    void markWaitlistPaymentFailed(UUID waitlistEntryId);
}
