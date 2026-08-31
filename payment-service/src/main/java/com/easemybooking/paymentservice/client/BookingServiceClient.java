package com.easemybooking.paymentservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@FeignClient(name = "bookingservice")
public interface BookingServiceClient {

    @PatchMapping("/internal/bookings/{bookingId}/payment-success")
    BookingResponse paymentSuccess(@PathVariable("bookingId") UUID bookingId);

    @PatchMapping("/internal/bookings/{bookingId}/payment-failed")
    BookingResponse paymentFailed(@PathVariable("bookingId") UUID bookingId);

    // Admin path -- forwards the calling admin's own JWT (via FeignConfig's
    // auth-forwarding interceptor), so booking-service's own
    // @PreAuthorize("hasRole('ADMIN')") on this path is checked against the
    // real caller, not a service credential.
    @PatchMapping("/internal/bookings/{bookingId}/admin-confirm")
    BookingResponse adminConfirm(@PathVariable("bookingId") UUID bookingId);
}
