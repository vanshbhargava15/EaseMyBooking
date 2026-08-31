package com.easemybooking.bookingservice.service;

import com.easemybooking.bookingservice.client.*;
import com.easemybooking.bookingservice.dto.*;
import com.easemybooking.bookingservice.entity.Booking;
import com.easemybooking.bookingservice.entity.BookingStatus;
import com.easemybooking.bookingservice.exceptions.*;
import com.easemybooking.bookingservice.provider.PlaceDataProvider;
import com.easemybooking.bookingservice.provider.SlotDataProvider;
import com.easemybooking.bookingservice.repository.BookingRepository;
import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final PlaceDataProvider placeDataProvider;
    private final SlotDataProvider slotDataProvider;
    private final InventoryServiceClient inventoryServiceClient;

    @Value("${app.booking.admin-confirmation-window-minutes:10}")
    private long adminConfirmationWindowMinutes;

    @Override
    @Transactional
    public BookingResponseDTO createBooking(Long userId, BookingRequestDTO request) {
        validateNumberOfPeople(request);

        PlaceDetailsResponseDTO place = placeDataProvider.getPlaceDetails(request.getPlaceId());
        SlotDetailsResponseDTO slot = slotDataProvider.getSlotDetails(request.getSlotId());

        validateSlotBelongsToPlace(request, slot);

        if (!request.getVisitDate().equals(slot.getSlotStartDateTime().toLocalDate())) {
            throw new SlotNotAvailableException("Selected slot is not available on the selected date");
        }

        int requestedTickets = request.getNumberOfAdults()
                + request.getNumberOfChildren()
                + request.getNumberOfSeniorCitizens();

        BigDecimal totalAmount = calculateTotalAmount(request, place);

        HoldResponse hold;
        try {
            hold = inventoryServiceClient.createHold(
                    request.getSlotId(),
                    new HoldCreateRequest(requestedTickets)
            );
        } catch (FeignException.Conflict ex) {
            throw new SlotNotAvailableException("Selected slot does not have enough availability");
        }

        Booking booking = Booking.builder()
                .userId(userId)
                .visitDate(request.getVisitDate())
                .placeId(request.getPlaceId())
                .slotId(request.getSlotId())
                .holdId(hold.getId())
                .noOfAdult(request.getNumberOfAdults())
                .noOfChildren(request.getNumberOfChildren())
                .noOfSeniorCitizens(request.getNumberOfSeniorCitizens())
                .totalAmount(totalAmount)
                .bookingStatus(BookingStatus.PENDING)
                .paymentExpiresAt(LocalDateTime.now().plusMinutes(adminConfirmationWindowMinutes))
                .build();

        try {
            return convertToResponse(bookingRepository.save(booking));
        } catch (RuntimeException ex) {
            inventoryServiceClient.releaseHold(hold.getId());
            throw ex;
        }
    }

    @Override
    public void expirePendingBookings() {
        bookingRepository.findByBookingStatusAndPaymentExpiresAtBefore(BookingStatus.PENDING, LocalDateTime.now())
                .forEach(this::expirePendingBooking);
    }

    @Override
    public List<OwnerBookingResponseDTO> getBookingsForOwner(
            Long ownerId,
            UUID placeId
    ) {
        // Get all bookings for this place
        List<Booking> bookings =
                bookingRepository.findByPlaceIdOrderByCreatedAtDesc(placeId);

        return bookings.stream()
                .map(this::convertToOwnerResponse)
                .toList();
    }

    private OwnerBookingResponseDTO convertToOwnerResponse(
            Booking booking
    ) {

        SlotRemoteResponse slot =
                inventoryServiceClient.getSlotById(
                        booking.getSlotId()
                );

        return OwnerBookingResponseDTO.builder()
                .bookingId(booking.getBookingId())
                .userId(booking.getUserId())
                .placeId(booking.getPlaceId())
                .slotId(booking.getSlotId())
                .visitDate(booking.getVisitDate())
                .slotStartTime(slot.getStartTime())
                .slotEndTime(slot.getEndTime())
                .numberOfAdults(booking.getNoOfAdult())
                .numberOfChildren(booking.getNoOfChildren())
                .numberOfSeniorCitizens(booking.getNoOfSeniorCitizens())
                .totalAmount(booking.getTotalAmount())
                .bookingStatus(booking.getBookingStatus())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .build();
    }

    @Override
    public List<BookingResponseDTO> getMyBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public BookingResponseDTO getBookingById(Long userId, UUID bookingId) {
        Booking booking = findOwnedBooking(userId, bookingId);
        return convertToResponse(booking);
    }

    @Override
    @Transactional
    public BookingResponseDTO cancelBooking(Long userId, UUID bookingId) {
        Booking booking = findOwnedBooking(userId, bookingId);

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new BookingCancellationException("Booking is already cancelled");
        }

        if (booking.getBookingStatus() == BookingStatus.FAILED) {
            throw new BookingCancellationException("Failed booking cannot be cancelled");
        }

        if (booking.getBookingStatus() == BookingStatus.PENDING) {
            if (booking.getHoldId() != null) {
                inventoryServiceClient.releaseHold(booking.getHoldId());
            }
        } else if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            inventoryServiceClient.cancelConfirmedHold(booking.getHoldId());
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        return convertToResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO markPaymentSuccessful(Long userId, UUID bookingId) {
        Booking booking = findOwnedBooking(userId, bookingId);

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            return convertToResponse(booking);
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingStateException(
                    "Cannot confirm booking in status " + booking.getBookingStatus());
        }

        if (Boolean.TRUE.equals(booking.getWaitlistBooking())) {
            return convertToResponse(booking);
        }

        return confirmBookingAfterPayment(booking);
    }

    @Override
    @Transactional
    public BookingResponseDTO adminConfirmPayment(UUID bookingId) {
        // Deliberately findById, not findOwnedBooking -- an admin must be
        // able to act on any traveller's booking, not just their own.
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            return convertToResponse(booking); // idempotent, same as the traveller path
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingStateException(
                    "Cannot confirm booking in status " + booking.getBookingStatus());
        }

        if (booking.getPaymentExpiresAt() == null || !LocalDateTime.now().isBefore(booking.getPaymentExpiresAt())) {
            expirePendingBooking(booking);
            throw new InvalidBookingStateException("Payment window has expired. The booking is now FAILED.");
        }

        return confirmBookingAfterPayment(booking);
    }

    // Shared by the traveller-initiated payment-success path and the
    // admin-confirm path -- both end up doing exactly the same thing to
    // the booking and the underlying inventory hold once their own
    // preconditions (ownership, status, time window) have been checked.
    private BookingResponseDTO confirmBookingAfterPayment(Booking booking) {
        try {
            inventoryServiceClient.confirmHold(
                    booking.getHoldId(),
                    new ConfirmHoldRequest(booking.getBookingId().toString())
            );
        } catch (FeignException.Conflict ex) {
            booking.setBookingStatus(BookingStatus.FAILED);
            bookingRepository.save(booking);
            throw new InvalidBookingStateException("Payment could not confirm the inventory hold");
        }

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        return convertToResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO markPaymentFailed(Long userId, UUID bookingId) {
        Booking booking = findOwnedBooking(userId, bookingId);

        if (booking.getBookingStatus() == BookingStatus.FAILED) {
            return convertToResponse(booking);
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingStateException(
                    "Cannot fail booking in status " + booking.getBookingStatus());
        }

        if (booking.getHoldId() != null) {
            inventoryServiceClient.releaseHold(booking.getHoldId());
        }
        booking.setBookingStatus(BookingStatus.FAILED);
        return convertToResponse(bookingRepository.save(booking));
    }

    @Transactional
    public void expirePendingBooking(Booking booking) {
        if (booking.getBookingStatus() != BookingStatus.PENDING) return;
        if (Boolean.TRUE.equals(booking.getWaitlistBooking())) return;
        try {
            inventoryServiceClient.releaseHold(booking.getHoldId());
        } catch (Exception ignored) {
            // Hold may already have expired in Inventory Service; booking must still become FAILED.
        }
        booking.setBookingStatus(BookingStatus.FAILED);
        bookingRepository.save(booking);
    }

    private Booking findOwnedBooking(Long userId, UUID bookingId) {
        return bookingRepository.findByBookingIdAndUserId(bookingId, userId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));
    }

    private void validateNumberOfPeople(BookingRequestDTO request) {
        int totalPeople = request.getNumberOfAdults()
                + request.getNumberOfChildren()
                + request.getNumberOfSeniorCitizens();
        if (totalPeople <= 0) {
            throw new SlotNotAvailableException("At least one ticket must be booked");
        }
    }

    private void validateSlotBelongsToPlace(BookingRequestDTO request, SlotDetailsResponseDTO slot) {
        if (!slot.getPlaceId().equals(request.getPlaceId())) {
            throw new SlotNotAvailableException("Selected slot does not belong to the selected place");
        }
    }

    private BigDecimal calculateTotalAmount(BookingRequestDTO request, PlaceDetailsResponseDTO place) {
        BigDecimal adultAmount = place.getAdultPrice()
                .multiply(BigDecimal.valueOf(request.getNumberOfAdults()));
        BigDecimal childAmount = place.getChildrenPrice()
                .multiply(BigDecimal.valueOf(request.getNumberOfChildren()));
        BigDecimal seniorCitizenAmount = place.getSeniorCitizenPrice()
                .multiply(BigDecimal.valueOf(request.getNumberOfSeniorCitizens()));

        return adultAmount.add(childAmount).add(seniorCitizenAmount);
    }

    @Override
    @Transactional
    public BookingResponseDTO createWaitlistBooking(
            Long userId,
            WaitlistBookingRequestDTO request) {

        if (request.getUserId() != null && !request.getUserId().equals(userId)) {
            throw new AccessDeniedException("Waitlist booking user mismatch");
        }

        SlotDetailsResponseDTO slot =
                slotDataProvider.getSlotDetails(request.getSlotId());

        if (!slot.getPlaceId().equals(request.getPlaceId())) {
            throw new SlotNotAvailableException(
                    "Selected slot does not belong to the selected place");
        }

        Booking booking = Booking.builder()
                .userId(userId)
                .visitDate(request.getVisitDate())
                .placeId(request.getPlaceId())
                .slotId(request.getSlotId())
                .holdId(null)
                .noOfAdult(request.getQuantity())
                .noOfChildren(0)
                .noOfSeniorCitizens(0)
                .totalAmount(request.getAmount())
                .bookingStatus(BookingStatus.PENDING)
                .waitlistBooking(true)
                .waitlistEntryId(request.getWaitlistEntryId())
                .paymentExpiresAt(request.getVisitDate().atStartOfDay().plusDays(1))
                .build();

        return convertToResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO createInternalWaitlistBooking(WaitlistBookingRequestDTO request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("userId is required");
        }
        return createWaitlistBooking(request.getUserId(), request);
    }

    @Override
    @Transactional
    public BookingResponseDTO confirmInternalWaitlistBooking(
            UUID bookingId, WaitlistBookingAllocationRequestDTO request) {

        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!Boolean.TRUE.equals(booking.getWaitlistBooking())) {
            throw new InvalidBookingStateException("Booking is not a waitlist booking");
        }

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            return convertToResponse(booking);
        }

        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new InvalidBookingStateException(
                    "Cannot confirm waitlist booking in status " + booking.getBookingStatus());
        }

        booking.setHoldId(request.getHoldId());
        booking.setNoOfAdult(request.getQuantity());
        booking.setNoOfChildren(0);
        booking.setNoOfSeniorCitizens(0);
        booking.setTotalAmount(request.getFinalAmount());
        booking.setBookingStatus(BookingStatus.CONFIRMED);

        return convertToResponse(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO failInternalWaitlistBooking(UUID bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        if (!Boolean.TRUE.equals(booking.getWaitlistBooking())) {
            throw new InvalidBookingStateException("Booking is not a waitlist booking");
        }

        if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
            return convertToResponse(booking);
        }

        booking.setBookingStatus(BookingStatus.FAILED);
        return convertToResponse(bookingRepository.save(booking));
    }

    private BookingResponseDTO convertToResponse(Booking booking) {
        return BookingResponseDTO.builder()
                .bookingId(booking.getBookingId())
                .placeId(booking.getPlaceId())
                .visitDate(booking.getVisitDate())
                .slotId(booking.getSlotId())
                .holdId(booking.getHoldId())
                .totalAmount(booking.getTotalAmount())
                .numberOfAdults(booking.getNoOfAdult())
                .numberOfChildren(booking.getNoOfChildren())
                .numberOfSeniorCitizens(booking.getNoOfSeniorCitizens())
                .bookingStatus(booking.getBookingStatus())
                .waitlistBooking(booking.getWaitlistBooking())
                .waitlistEntryId(booking.getWaitlistEntryId())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .paymentExpiresAt(booking.getPaymentExpiresAt())
                .userId(booking.getUserId())
                .build();
    }
}
