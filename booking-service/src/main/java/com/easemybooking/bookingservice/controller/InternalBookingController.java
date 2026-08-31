package com.easemybooking.bookingservice.controller;

import com.easemybooking.bookingservice.dto.BookingResponseDTO;
import com.easemybooking.bookingservice.dto.WaitlistBookingAllocationRequestDTO;
import com.easemybooking.bookingservice.dto.WaitlistBookingRequestDTO;
import com.easemybooking.bookingservice.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/internal/bookings")
@RequiredArgsConstructor
public class InternalBookingController {

    private final BookingService bookingService;

    @PatchMapping("/{bookingId}/payment-success")
    public ResponseEntity<BookingResponseDTO> paymentSuccessful(
            Authentication authentication,
            @PathVariable UUID bookingId) {
        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(bookingService.markPaymentSuccessful(userId, bookingId));
    }

    @PatchMapping("/{bookingId}/payment-failed")
    public ResponseEntity<BookingResponseDTO> paymentFailed(
            Authentication authentication,
            @PathVariable UUID bookingId) {
        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(bookingService.markPaymentFailed(userId, bookingId));
    }

    // Called by Payment Service when an ADMIN manually confirms a
    // booking's payment. Not reachable via the gateway (same as the two
    // endpoints above) -- only reachable service-to-service, with the
    // admin's own JWT forwarded through Payment Service's Feign call.
    // @PreAuthorize is a second, redundant check here (Payment Service's
    // own controller already requires ADMIN) -- cheap defense in depth
    // since this endpoint has no ownership check to fall back on.
    @PatchMapping("/{bookingId}/admin-confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingResponseDTO> adminConfirm(@PathVariable UUID bookingId) {
        return ResponseEntity.ok(bookingService.adminConfirmPayment(bookingId));
    }

    @PostMapping("/waitlist")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingResponseDTO> createWaitlistBooking(
            @RequestBody WaitlistBookingRequestDTO request) {
        return ResponseEntity.status(201)
                .body(bookingService.createInternalWaitlistBooking(request));
    }

    @PostMapping("/waitlist/{bookingId}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingResponseDTO> confirmWaitlistBooking(
            @PathVariable UUID bookingId,
            @RequestBody WaitlistBookingAllocationRequestDTO request) {
        return ResponseEntity.ok(
                bookingService.confirmInternalWaitlistBooking(bookingId, request));
    }

    @PostMapping("/waitlist/{bookingId}/fail")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BookingResponseDTO> failWaitlistBooking(
            @PathVariable UUID bookingId) {
        return ResponseEntity.ok(
                bookingService.failInternalWaitlistBooking(bookingId));
    }
}
