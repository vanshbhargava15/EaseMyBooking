package com.easemybooking.inventoryservice.client;

import com.easemybooking.inventoryservice.dto.WaitlistBookingCreateRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@FeignClient(name = "bookingservice")
public interface BookingServiceClient {

    @PostMapping("/internal/bookings/waitlist")
    BookingResponse createWaitlistBooking(
            @RequestHeader("X-Internal-Secret") String internalSecret,
            @RequestBody WaitlistBookingCreateRequest request);

    @PostMapping("/internal/bookings/waitlist/{bookingId}/confirm")
    BookingResponse confirmWaitlistBooking(
            @RequestHeader("X-Internal-Secret") String internalSecret,
            @PathVariable("bookingId") UUID bookingId,
            @RequestBody WaitlistBookingAllocationRequest request);

    @PostMapping("/internal/bookings/waitlist/{bookingId}/fail")
    BookingResponse failWaitlistBooking(
            @RequestHeader("X-Internal-Secret") String internalSecret,
            @PathVariable("bookingId") UUID bookingId);
}
