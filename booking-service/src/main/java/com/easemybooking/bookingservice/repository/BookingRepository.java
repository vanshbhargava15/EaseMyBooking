package com.easemybooking.bookingservice.repository;

import com.easemybooking.bookingservice.entity.Booking;
import com.easemybooking.bookingservice.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    Optional<Booking> findByBookingIdAndUserId(UUID bookingId, Long userId);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByPlaceIdOrderByCreatedAtDesc(UUID placeId);

    List<Booking> findByBookingStatusAndPaymentExpiresAtBeforeAndWaitlistBookingFalse(BookingStatus status, java.time.LocalDateTime cutoff);

    Iterable<Booking> findByBookingStatusAndPaymentExpiresAtBefore(BookingStatus bookingStatus, LocalDateTime now);
}
