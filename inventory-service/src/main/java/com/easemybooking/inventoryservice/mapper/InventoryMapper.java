package com.easemybooking.inventoryservice.mapper;

import com.easemybooking.inventoryservice.dto.HoldResponse;
import com.easemybooking.inventoryservice.dto.SlotCreateRequest;
import com.easemybooking.inventoryservice.dto.SlotResponse;
import com.easemybooking.inventoryservice.dto.WaitlistEntryResponse;
import com.easemybooking.inventoryservice.dto.WaitlistJoinRequest;
import com.easemybooking.inventoryservice.model.Slot;
import com.easemybooking.inventoryservice.model.SlotHold;
import com.easemybooking.inventoryservice.model.WaitlistEntry;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class InventoryMapper {

    public Slot toEntity(String placeId, SlotCreateRequest request) {
        return Slot.builder()
                .placeId(placeId)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .totalCapacity(request.getTotalCapacity())
                .waitlistCutoffAt(request.getWaitlistCutoffAt())
                .waitlistPricePerReservation(request.getWaitlistPricePerReservation())
                .build();
    }

    public SlotResponse toResponse(Slot slot) {
        return SlotResponse.builder()
                .id(slot.getId())
                .placeId(slot.getPlaceId())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .totalCapacity(slot.getTotalCapacity())
                .bookedCount(slot.getBookedCount())
                .heldCount(slot.getHeldCount())
                .waitlistAvailableCount(slot.getReservedForWaitlist())
                .availableCount(Math.max(0, slot.getAvailableCount()))
                .status(slot.getStatus())
                .waitlistCutoffAt(slot.getWaitlistCutoffAt())
                .waitlistProcessed(slot.getWaitlistProcessed())
                .waitlistPricePerReservation(slot.getWaitlistPricePerReservation())
                .createdAt(slot.getCreatedAt())
                .updatedAt(slot.getUpdatedAt())
                .build();
    }

    public WaitlistEntry toEntity(UUID slotId, String userId, WaitlistJoinRequest request) {
        return WaitlistEntry.builder()
                .slotId(slotId)
                .userId(userId)
                .requestedQuantity(request.getRequestedQuantity())
                .allowPartial(request.getAllowPartial())
                .build();
    }

    public WaitlistEntryResponse toResponse(WaitlistEntry entry, Slot slot) {
        return WaitlistEntryResponse.builder()
                .id(entry.getId())
                .slotId(entry.getSlotId())
                .placeId(slot.getPlaceId())
                .slotStartTime(slot.getStartTime())
                .slotEndTime(slot.getEndTime())
                .userId(entry.getUserId())
                .requestedQuantity(entry.getRequestedQuantity())
                .allowPartial(entry.getAllowPartial())
                .allocatedQuantity(entry.getAllocatedQuantity())
                .allocationHoldId(entry.getAllocationHoldId())
                .pricePerReservation(entry.getPricePerReservation())
                .amountPaid(entry.getAmountPaid())
                .finalAmount(entry.getFinalAmount())
                .refundAmount(entry.getRefundAmount())
                .paymentId(entry.getPaymentId())
                .bookingId(entry.getBookingId())
                .status(entry.getStatus())
                .createdAt(entry.getCreatedAt())
                .build();
    }

    public HoldResponse toResponse(SlotHold hold) {
        return HoldResponse.builder()
                .id(hold.getId())
                .slotId(hold.getSlotId())
                .userId(hold.getUserId())
                .quantity(hold.getQuantity())
                .status(hold.getStatus())
                .bookingId(hold.getBookingId())
                .expiresAt(hold.getExpiresAt())
                .createdAt(hold.getCreatedAt())
                .build();
    }
}
