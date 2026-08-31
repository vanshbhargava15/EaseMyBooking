package com.easemybooking.inventoryservice.service.impl;

import com.easemybooking.inventoryservice.client.BookingResponse;
import com.easemybooking.inventoryservice.client.BookingServiceClient;
import com.easemybooking.inventoryservice.client.PlaceDTO;
import com.easemybooking.inventoryservice.client.WaitlistBookingAllocationRequest;
import com.easemybooking.inventoryservice.client.PaymentServiceClient;
import com.easemybooking.inventoryservice.client.PlaceServiceClient;
import com.easemybooking.inventoryservice.dto.*;
import com.easemybooking.inventoryservice.enums.HoldStatus;
import com.easemybooking.inventoryservice.enums.SlotStatus;
import com.easemybooking.inventoryservice.enums.WaitlistStatus;
import com.easemybooking.inventoryservice.exception.*;
import com.easemybooking.inventoryservice.mapper.InventoryMapper;
import com.easemybooking.inventoryservice.model.Slot;
import com.easemybooking.inventoryservice.model.SlotHold;
import com.easemybooking.inventoryservice.model.WaitlistEntry;
import com.easemybooking.inventoryservice.repository.SlotHoldRepository;
import com.easemybooking.inventoryservice.repository.SlotRepository;
import com.easemybooking.inventoryservice.repository.WaitlistRepository;
import com.easemybooking.inventoryservice.security.AuthenticatedUser;
import com.easemybooking.inventoryservice.service.InventoryService;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private static final long HOLD_TTL_MINUTES = 10;

    private static final List<WaitlistStatus> ACTIVE_WAITLIST_STATUSES =
            List.of(WaitlistStatus.WAITING);

    private final SlotRepository slotRepository;
    private final SlotHoldRepository slotHoldRepository;
    private final WaitlistRepository waitlistRepository;
    private final InventoryMapper mapper;
    private final PlaceServiceClient placeServiceClient;
    private final BookingServiceClient bookingServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    @Value("${app.internal.secret}")
    private String internalSecret;

    @Override
    @Transactional
    public SlotResponse createSlot(String placeId, SlotCreateRequest request, AuthenticatedUser owner) {
        assertOwnsPlace(placeId, owner);

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }

        if (request.getWaitlistCutoffAt() != null &&
                !request.getWaitlistCutoffAt().isBefore(request.getStartTime())) {
            throw new IllegalArgumentException("waitlistCutoffAt must be before slot startTime");
        }

        if (request.getWaitlistCutoffAt() != null &&
                request.getWaitlistPricePerReservation() == null) {
            throw new IllegalArgumentException(
                    "waitlistPricePerReservation is required when waitlist cutoff is configured");
        }

        boolean overlapping = slotRepository.existsOverlappingSlot(
                placeId, request.getStartTime(), request.getEndTime());

        if (overlapping) {
            throw new IllegalArgumentException(
                    "A slot already exists that overlaps with this time range");
        }

        return mapper.toResponse(slotRepository.save(mapper.toEntity(placeId, request)));
    }

    @Override
    public SlotResponse getSlotById(UUID slotId) {
        return mapper.toResponse(findSlotOrThrow(slotId));
    }

    @Override
    public List<SlotResponse> getSlotsForPlaceOnDate(String placeId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        return slotRepository.findByPlaceIdAndStartTimeBetween(placeId, startOfDay, endOfDay)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public SlotResponse updateSlot(UUID slotId, SlotUpdateRequest request, AuthenticatedUser owner) {
        Slot slot = findSlotOrThrow(slotId);
        assertOwnsPlace(slot.getPlaceId(), owner);

        if (request.getStartTime() != null &&
                request.getEndTime() != null &&
                !request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("endTime must be after startTime");
        }

        if (request.getStartTime() != null) slot.setStartTime(request.getStartTime());
        if (request.getEndTime() != null) slot.setEndTime(request.getEndTime());
        if (request.getStatus() != null) slot.setStatus(request.getStatus());

        if (request.getWaitlistCutoffAt() != null) {
            if (!request.getWaitlistCutoffAt().isBefore(slot.getStartTime())) {
                throw new IllegalArgumentException("waitlistCutoffAt must be before slot startTime");
            }
            if (request.getWaitlistCutoffAt() != null &&
                    request.getWaitlistPricePerReservation() == null) {
                throw new IllegalArgumentException(
                        "waitlistPricePerReservation is required when waitlist cutoff is configured");
            }
            if (request.getWaitlistPricePerReservation() != null) {
                if (Boolean.TRUE.equals(slot.getWaitlistProcessed())) {
                    throw new IllegalArgumentException(
                            "Waitlist price cannot be changed after waitlist processing");
                }

                slot.setWaitlistPricePerReservation(
                        request.getWaitlistPricePerReservation()
                );
            }
            slot.setWaitlistCutoffAt(request.getWaitlistCutoffAt());
        }

        if (request.getTotalCapacity() != null) {
            int oldCapacity = slot.getTotalCapacity();
            int newCapacity = request.getTotalCapacity();
            int committed = slot.getBookedCount() + slot.getHeldCount();

            if (newCapacity < committed) {
                throw new InsufficientAvailabilityException(
                        "Cannot reduce totalCapacity below booked+held count (" + committed + ")");
            }

            int delta = newCapacity - oldCapacity;

            if (delta != 0 && hasActiveWaitlistBeforeCutoff(slot)) {
                slot.setReservedForWaitlist(
                        Math.max(0, slot.getReservedForWaitlist() + delta));
            }

            slot.setTotalCapacity(newCapacity);
        }

        return mapper.toResponse(slotRepository.save(slot));
    }

    @Override
    @Transactional
    public void deleteSlot(UUID slotId, AuthenticatedUser owner) {
        Slot slot = findSlotOrThrow(slotId);
        assertOwnsPlace(slot.getPlaceId(), owner);
        slot.setStatus(SlotStatus.CLOSED);
        slotRepository.save(slot);
    }

    @Override
    public AvailabilityResponse getAvailability(UUID slotId) {
        Slot slot = findSlotOrThrow(slotId);
        int available = Math.max(0, slot.getAvailableCount());

        return AvailabilityResponse.builder()
                .slotId(slot.getId())
                .totalCapacity(slot.getTotalCapacity())
                .bookedCount(slot.getBookedCount())
                .heldCount(slot.getHeldCount())
                .availableCount(available)
                .soldOut(available <= 0)
                .build();
    }

    @Override
    @Transactional
    public HoldResponse createHold(UUID slotId, HoldCreateRequest request, AuthenticatedUser user) {
        Slot slot = findSlotOrThrow(slotId);

        if (slot.getStatus() != SlotStatus.OPEN) {
            throw new InsufficientAvailabilityException("Slot is not open for booking: " + slotId);
        }

        int rowsUpdated = slotRepository.tryIncrementHeldCount(slotId, request.getQuantity());

        if (rowsUpdated == 0) {
            throw new InsufficientAvailabilityException(
                    "Not enough availability on slot " + slotId +
                            " for quantity " + request.getQuantity());
        }

        SlotHold hold = SlotHold.builder()
                .slotId(slotId)
                .userId(String.valueOf(user.userId()))
                .quantity(request.getQuantity())
                .expiresAt(LocalDateTime.now().plusMinutes(HOLD_TTL_MINUTES))
                .build();

        return mapper.toResponse(slotHoldRepository.save(hold));
    }

    @Override
    @Transactional
    public HoldResponse confirmHold(UUID holdId, ConfirmHoldRequest request) {
        SlotHold hold = findHoldOrThrow(holdId);

        if (hold.getStatus() != HoldStatus.ACTIVE) {
            throw new InvalidHoldStateException(
                    "Cannot confirm a hold that is not ACTIVE (current status: " + hold.getStatus() + ")");
        }

        if (hold.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidHoldStateException("Hold has already expired: " + holdId);
        }

        int rowsUpdated = slotRepository.confirmHold(
                hold.getSlotId(), hold.getQuantity());

        if (rowsUpdated == 0) {
            throw new InvalidHoldStateException(
                    "Unable to confirm hold -- slot state inconsistent: " + holdId);
        }

        hold.setStatus(HoldStatus.CONFIRMED);
        hold.setBookingId(request.getBookingId());

        return mapper.toResponse(slotHoldRepository.save(hold));
    }

    @Override
    @Transactional
    public void releaseHold(UUID holdId) {
        SlotHold hold = findHoldOrThrow(holdId);

        if (hold.getStatus() != HoldStatus.ACTIVE) {
            return;
        }

        int released = slotRepository.decrementHeldCount(
                hold.getSlotId(), hold.getQuantity());

        if (released == 0) {
            throw new InvalidHoldStateException(
                    "Unable to release inventory for hold: " + holdId);
        }

        hold.setStatus(HoldStatus.RELEASED);
        slotHoldRepository.save(hold);

        quarantineIfWaitlistActive(hold.getSlotId(), hold.getQuantity());
    }

    @Override
    @Transactional
    public void cancelConfirmedHold(UUID holdId) {
        SlotHold hold = findHoldOrThrow(holdId);

        if (hold.getStatus() == HoldStatus.RELEASED ||
                hold.getStatus() == HoldStatus.EXPIRED) {
            return;
        }

        if (hold.getStatus() == HoldStatus.ACTIVE) {
            releaseHold(holdId);
            return;
        }

        if (hold.getStatus() != HoldStatus.CONFIRMED) {
            throw new InvalidHoldStateException(
                    "Cannot cancel hold in status " + hold.getStatus());
        }

        int rowsUpdated = slotRepository.decrementBookedCount(
                hold.getSlotId(), hold.getQuantity());

        if (rowsUpdated == 0) {
            throw new InvalidHoldStateException(
                    "Unable to release confirmed inventory for hold: " + holdId);
        }

        hold.setStatus(HoldStatus.RELEASED);
        slotHoldRepository.save(hold);

        quarantineIfWaitlistActive(hold.getSlotId(), hold.getQuantity());
    }

    @Override
    @Transactional
    public WaitlistEntryResponse joinWaitlist(
            UUID slotId,
            WaitlistJoinRequest request,
            AuthenticatedUser user) {

        Slot slot = findSlotOrThrow(slotId);

        if (slot.getStatus() != SlotStatus.OPEN) {
            throw new InsufficientAvailabilityException("Slot is not open");
        }
        if (slot.getWaitlistCutoffAt() == null) {
            throw new IllegalArgumentException("Waitlist is not enabled for this slot");
        }
        if (!slot.getWaitlistCutoffAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Waitlist cutoff has already passed");
        }
        if (Boolean.TRUE.equals(slot.getWaitlistProcessed())) {
            throw new IllegalArgumentException("Waitlist has already been processed");
        }
        if (slot.getAvailableCount() > 0) {
            throw new InsufficientAvailabilityException(
                    "Slot still has public availability; waitlist is only for a full slot");
        }

        boolean alreadyWaiting = waitlistRepository
                .findByUserIdOrderByCreatedAtDesc(String.valueOf(user.userId()))
                .stream()
                .anyMatch(e -> e.getSlotId().equals(slotId) &&
                        e.getStatus() == WaitlistStatus.WAITING);

        if (alreadyWaiting) {
            throw new IllegalArgumentException(
                    "You are already on the waitlist for this slot");
        }

        BigDecimal price = slot.getWaitlistPricePerReservation();
        if (price == null) {
            throw new IllegalStateException("Waitlist price is not configured for this slot");
        }

        BigDecimal amount = price.multiply(
                BigDecimal.valueOf(request.getRequestedQuantity()));

        WaitlistEntry entry = mapper.toEntity(
                slotId, String.valueOf(user.userId()), request);
        entry.setPricePerReservation(price);
        entry.setAmountPaid(BigDecimal.ZERO);
        entry.setFinalAmount(BigDecimal.ZERO);
        entry.setRefundAmount(BigDecimal.ZERO);

        WaitlistEntry saved = waitlistRepository.saveAndFlush(entry);

        WaitlistBookingCreateRequest bookingRequest = new WaitlistBookingCreateRequest(
                user.userId(),
                saved.getId(),
                UUID.fromString(slot.getPlaceId()),
                slot.getId(),
                slot.getStartTime().toLocalDate(),
                request.getRequestedQuantity(),
                amount);

        try {
            BookingResponse booking = bookingServiceClient.createWaitlistBooking(
                    internalSecret, bookingRequest);
            saved.setBookingId(booking.getBookingId());
            return mapper.toResponse(waitlistRepository.save(saved), slot);
        } catch (FeignException ex) {
            throw new IllegalStateException(
                    "Unable to create the waitlist payment reservation", ex);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<WaitlistEntryResponse> getMyWaitlist(AuthenticatedUser user) {
        return waitlistRepository
                .findByUserIdOrderByCreatedAtDesc(String.valueOf(user.userId()))
                .stream()
                .map(entry -> mapper.toResponse(
                        entry, findSlotOrThrow(entry.getSlotId())))
                .toList();
    }

    @Override
    @Transactional
    public void processWaitlistBatch(UUID slotId, AuthenticatedUser owner) {
        Slot slot = findSlotOrThrow(slotId);
        assertOwnsPlace(slot.getPlaceId(), owner);

        if (slot.getWaitlistCutoffAt() == null) {
            throw new IllegalArgumentException("Waitlist is not enabled for this slot");
        }

        if (slot.getWaitlistCutoffAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Waitlist cutoff has not been reached");
        }

        processWaitlistBatchInternal(slotId);
    }

    @Transactional
    public void processWaitlistBatchInternal(UUID slotId) {
        Slot slot = findSlotOrThrow(slotId);

        if (Boolean.TRUE.equals(slot.getWaitlistProcessed())) {
            return;
        }

        List<WaitlistEntry> waiting = waitlistRepository
                .findBySlotIdAndStatusOrderByCreatedAtAsc(
                        slotId, WaitlistStatus.WAITING);

        int pool = Math.max(0, slot.getReservedForWaitlist());

        for (WaitlistEntry entry : waiting) {
            if (entry.getBookingId() == null ||
                    entry.getAmountPaid() == null ||
                    entry.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
                entry.setAllocatedQuantity(0);
                entry.setFinalAmount(BigDecimal.ZERO);
                entry.setRefundAmount(BigDecimal.ZERO);
                entry.setStatus(WaitlistStatus.NOT_FULFILLED);
                waitlistRepository.save(entry);
                continue;
            }

            if (pool <= 0) {
                failWaitlistBooking(entry);
                continue;
            }

            int requested = entry.getRequestedQuantity();
            int allocated;

            if (requested <= pool) {
                allocated = requested;
            } else if (Boolean.TRUE.equals(entry.getAllowPartial())) {
                allocated = pool;
            } else {
                failWaitlistBooking(entry);
                continue;
            }

            UUID holdId = allocateAndHold(slot, entry, allocated);
            BigDecimal finalAmount = entry.getPricePerReservation()
                    .multiply(BigDecimal.valueOf(allocated));
            BigDecimal refund = entry.getAmountPaid().subtract(finalAmount);

            if (refund.compareTo(BigDecimal.ZERO) > 0) {
                requestRefund(entry, refund);
            }

            try {
                bookingServiceClient.confirmWaitlistBooking(
                        internalSecret,
                        entry.getBookingId(),
                        new WaitlistBookingAllocationRequest(
                                holdId, allocated, finalAmount));
            } catch (FeignException ex) {
                slotRepository.decrementBookedCount(slotId, allocated);
                slotHoldRepository.deleteById(holdId);
                throw new IllegalStateException(
                        "Unable to finalize waitlist booking " + entry.getBookingId() + ex);
            }

            entry.setAllocatedQuantity(allocated);
            entry.setAllocationHoldId(holdId);
            entry.setFinalAmount(finalAmount);
            entry.setRefundAmount(refund.max(BigDecimal.ZERO));
            entry.setStatus(allocated == requested
                    ? WaitlistStatus.FULFILLED
                    : WaitlistStatus.PARTIALLY_FULFILLED);
            pool -= allocated;
            waitlistRepository.save(entry);
        }

        slotRepository.releaseWaitlistPoolToPublic(slotId);
        slotRepository.markWaitlistProcessed(slotId);
    }

    private void failWaitlistBooking(WaitlistEntry entry) {
        try {
            if (entry.getBookingId() != null) {
                bookingServiceClient.failWaitlistBooking(internalSecret, entry.getBookingId());
            }
        } catch (FeignException ex) {
            throw new IllegalStateException(
                    "Unable to fail waitlist booking " + entry.getBookingId(), ex);
        }

        BigDecimal paid = entry.getAmountPaid() == null
                ? BigDecimal.ZERO : entry.getAmountPaid();
        entry.setAllocatedQuantity(0);
        entry.setFinalAmount(BigDecimal.ZERO);
        entry.setRefundAmount(paid);
        entry.setStatus(WaitlistStatus.NOT_FULFILLED);
        waitlistRepository.save(entry);

        if (paid.compareTo(BigDecimal.ZERO) > 0) {
            requestRefund(entry, paid);
        }
    }

    private void requestRefund(WaitlistEntry entry, BigDecimal refundAmount) {
        if (entry.getPaymentId() == null) {
            throw new InvalidWaitlistStateException(
                    "Cannot refund waitlist entry without paymentId: " + entry.getId());
        }
        try {
            paymentServiceClient.refund(
                    internalSecret, entry.getPaymentId(), refundAmount);
        } catch (FeignException ex) {
            throw new IllegalStateException(
                    "Unable to refund waitlist payment " + entry.getPaymentId(), ex);
        }
    }

    private UUID allocateAndHold(Slot slot, WaitlistEntry entry, int quantity) {
        if (quantity <= 0) {
            throw new InvalidWaitlistStateException(
                    "Waitlist allocation quantity must be positive");
        }

        int rowsUpdated = slotRepository.allocateFromWaitlistPool(
                slot.getId(), quantity);

        if (rowsUpdated == 0) {
            throw new InvalidWaitlistStateException(
                    "Waitlist pool does not contain enough inventory for entry: " +
                            entry.getId());
        }

        SlotHold hold = SlotHold.builder()
                .slotId(entry.getSlotId())
                .userId(entry.getUserId())
                .quantity(quantity)
                .expiresAt(LocalDateTime.now().plusMinutes(HOLD_TTL_MINUTES))
                .build();

        SlotHold saved = slotHoldRepository.save(hold);
        int confirmed = slotRepository.confirmHold(
                slot.getId(), quantity);
        if (confirmed == 0) {
            slotHoldRepository.deleteById(saved.getId());
            throw new InvalidWaitlistStateException(
                    "Unable to confirm waitlist allocation for entry: " + entry.getId());
        }
        saved.setStatus(HoldStatus.CONFIRMED);
        saved.setBookingId(String.valueOf(entry.getBookingId()));
        slotHoldRepository.save(saved);
        return saved.getId();
    }

    @Transactional
    public void markWaitlistPaymentSuccessful(UUID waitlistEntryId, UUID paymentId, BigDecimal amount) {
        WaitlistEntry entry = waitlistRepository.findById(waitlistEntryId)
                .orElseThrow(() -> new WaitlistEntryNotFoundException(waitlistEntryId));

        if (entry.getAmountPaid() != null &&
                entry.getAmountPaid().compareTo(BigDecimal.ZERO) > 0) {
            return;
        }

        BigDecimal expected = entry.getPricePerReservation()
                .multiply(BigDecimal.valueOf(entry.getRequestedQuantity()));
        if (amount.compareTo(expected) != 0) {
            throw new IllegalArgumentException("Waitlist payment amount does not match the expected amount");
        }

        entry.setPaymentId(paymentId);
        entry.setAmountPaid(amount);
        waitlistRepository.save(entry);
    }

    @Transactional
    public void markWaitlistPaymentFailed(UUID waitlistEntryId) {
        WaitlistEntry entry = waitlistRepository.findById(waitlistEntryId)
                .orElseThrow(() -> new WaitlistEntryNotFoundException(waitlistEntryId));
        if (entry.getStatus() == WaitlistStatus.WAITING) {
            entry.setStatus(WaitlistStatus.NOT_FULFILLED);
            entry.setAllocatedQuantity(0);
            entry.setFinalAmount(BigDecimal.ZERO);
            entry.setRefundAmount(BigDecimal.ZERO);
            waitlistRepository.save(entry);
        }
    }

    private void quarantineIfWaitlistActive(UUID slotId, int quantity) {
        Slot slot = findSlotOrThrow(slotId);

        if (Boolean.TRUE.equals(slot.getWaitlistProcessed()) ||
                slot.getWaitlistCutoffAt() == null) {
            return;
        }

        boolean active = waitlistRepository.existsBySlotIdAndStatusIn(
                slotId, ACTIVE_WAITLIST_STATUSES);

        if (!active) {
            return;
        }

        slotRepository.quarantineToWaitlistPool(slotId, quantity);

        if (!slot.getWaitlistCutoffAt().isAfter(LocalDateTime.now())) {
            processWaitlistBatchInternal(slotId);
        }
    }

    private boolean hasActiveWaitlistBeforeCutoff(Slot slot) {
        if (Boolean.TRUE.equals(slot.getWaitlistProcessed()) ||
                slot.getWaitlistCutoffAt() == null ||
                !slot.getWaitlistCutoffAt().isAfter(LocalDateTime.now())) {
            return false;
        }

        return waitlistRepository.existsBySlotIdAndStatusIn(
                slot.getId(), ACTIVE_WAITLIST_STATUSES);
    }

    private void assertOwnsPlace(String placeId, AuthenticatedUser owner) {
        PlaceDTO place;

        try {
            place = placeServiceClient.getPlaceById(placeId);
        } catch (FeignException.NotFound ex) {
            throw new PlaceNotFoundException(placeId);
        }

        if (!place.getOwnerId().equals(owner.userId())) {
            throw new NotPlaceOwnerException();
        }
    }

    private Slot findSlotOrThrow(UUID slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new SlotNotFoundException(slotId));
    }

    private SlotHold findHoldOrThrow(UUID holdId) {
        return slotHoldRepository.findById(holdId)
                .orElseThrow(() -> new HoldNotFoundException(holdId));
    }
}
