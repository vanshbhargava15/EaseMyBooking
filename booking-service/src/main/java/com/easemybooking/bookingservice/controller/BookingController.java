package com.easemybooking.bookingservice.controller;

import com.easemybooking.bookingservice.dto.BookingRequestDTO;
import com.easemybooking.bookingservice.dto.BookingResponseDTO;
import com.easemybooking.bookingservice.dto.OwnerBookingResponseDTO;
import com.easemybooking.bookingservice.dto.WaitlistBookingRequestDTO;
import com.easemybooking.bookingservice.provider.UserContextProvider;
import com.easemybooking.bookingservice.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasRole('TRAVELLER')")
    public ResponseEntity<BookingResponseDTO> createBooking(Authentication authentication, @Valid @RequestBody BookingRequestDTO request) {
        Long userId = Long.valueOf(authentication.getName());
        BookingResponseDTO response = bookingService.createBooking(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('TRAVELLER')")
    public ResponseEntity<List<BookingResponseDTO>> getMyBookings(Authentication authentication) {
        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(bookingService.getMyBookings(userId));
    }

    @GetMapping("/{bookingId}")
    @PreAuthorize("hasRole('TRAVELLER')")
    public ResponseEntity<BookingResponseDTO> getBookingById(Authentication authentication, @PathVariable UUID bookingId) {
        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(bookingService.getBookingById(userId, bookingId));
    }

    @DeleteMapping("/{bookingId}")
    @PreAuthorize("hasRole('TRAVELLER')")
    public ResponseEntity<BookingResponseDTO> cancelBooking(Authentication authentication, @PathVariable UUID bookingId) {
        Long userId = Long.valueOf(authentication.getName());
        return ResponseEntity.ok(bookingService.cancelBooking(userId, bookingId));
    }
    @GetMapping("/owner/place/{placeId}")
    @PreAuthorize("hasRole('OWNER')")
    public ResponseEntity<List<OwnerBookingResponseDTO>> getPlaceBookings(
            Authentication authentication,
            @PathVariable UUID placeId
    ) {

        Long ownerId = Long.valueOf(authentication.getName());

        return ResponseEntity.ok(
                bookingService.getBookingsForOwner(
                        ownerId,
                        placeId
                )
        );
    }
}
