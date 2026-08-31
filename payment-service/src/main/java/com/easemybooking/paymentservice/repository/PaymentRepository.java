package com.easemybooking.paymentservice.repository;

import com.easemybooking.paymentservice.entity.Payment;
import com.easemybooking.paymentservice.entity.PaymentStatus;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    Optional<Payment> findByBookingId(UUID bookingId);

    java.util.List<Payment> findByStatusAndCreatedAtBefore(PaymentStatus status, java.time.LocalDateTime cutoff);

    @Query("SELECT COALESCE(SUM(p.amount - p.refundedAmount), 0) FROM Payment p " +
            "WHERE p.placeId = :placeId AND p.status IN ('SUCCESS', 'PARTIALLY_REFUNDED', 'REFUNDED') AND p.createdAt >= :from")
    BigDecimal sumRevenueSince(@Param("placeId") UUID placeId, @Param("from") LocalDateTime from);

}
