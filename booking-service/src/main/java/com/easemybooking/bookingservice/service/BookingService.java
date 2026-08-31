package com.easemybooking.bookingservice.service;

import com.easemybooking.bookingservice.dto.BookingRequestDTO;
import com.easemybooking.bookingservice.dto.BookingResponseDTO;
import com.easemybooking.bookingservice.dto.OwnerBookingResponseDTO;
import com.easemybooking.bookingservice.dto.WaitlistBookingRequestDTO;
import com.easemybooking.bookingservice.dto.WaitlistBookingAllocationRequestDTO;

import java.util.List;
import java.util.UUID;

public interface BookingService {
    BookingResponseDTO createBooking(Long userId, BookingRequestDTO request);

    List<BookingResponseDTO> getMyBookings(Long userId);

    BookingResponseDTO getBookingById(Long userId, UUID bookingId);

    BookingResponseDTO cancelBooking(Long userId, UUID bookingId);

    BookingResponseDTO markPaymentSuccessful(Long userId, UUID bookingId);

    BookingResponseDTO markPaymentFailed(Long userId, UUID bookingId);

    List<OwnerBookingResponseDTO> getBookingsForOwner(Long ownerId, UUID placeId);

    // Admin path -- deliberately no userId/ownership param, since an
    // admin must be able to confirm any traveller's booking. The time-
    // window rule is enforced inside the implementation, not here.
    BookingResponseDTO adminConfirmPayment(UUID bookingId);

    BookingResponseDTO createWaitlistBooking(
            Long userId,
            WaitlistBookingRequestDTO request
    );
    void expirePendingBookings();

    BookingResponseDTO createInternalWaitlistBooking(WaitlistBookingRequestDTO request);
    BookingResponseDTO confirmInternalWaitlistBooking(UUID bookingId, WaitlistBookingAllocationRequestDTO request);
    BookingResponseDTO failInternalWaitlistBooking(UUID bookingId);

//    BookingResponseDTO confirmBooking(UUID bookingId, UUID userId);
}
