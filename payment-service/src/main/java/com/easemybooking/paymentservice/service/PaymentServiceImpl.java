package com.easemybooking.paymentservice.service;

import com.easemybooking.paymentservice.client.BookingResponse;
import com.easemybooking.paymentservice.client.BookingServiceClient;
import com.easemybooking.paymentservice.client.InventoryServiceClient;
import com.easemybooking.paymentservice.dto.PaymentRequest;
import com.easemybooking.paymentservice.dto.PaymentResponse;
import com.easemybooking.paymentservice.dto.RevenueResponse;
import com.easemybooking.paymentservice.entity.Payment;
import com.easemybooking.paymentservice.entity.PaymentStatus;
import com.easemybooking.paymentservice.repository.PaymentRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingServiceClient bookingServiceClient;
    private final InventoryServiceClient inventoryServiceClient;

    @Value("${app.internal.secret}")
    private String internalSecret;

    @Override
    public PaymentResponse pay(Long userId, PaymentRequest request) {
        Payment payment = paymentRepository.findByBookingId(request.getBookingId()).orElse(null);
        if (payment != null && !payment.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Payment does not belong to this user");
        }
        if (payment != null && payment.getStatus() == PaymentStatus.SUCCESS) {
            return toResponse(payment, null);
        }
        if (payment == null) {
            payment = Payment.builder()
                    .bookingId(request.getBookingId())
                    .userId(userId)
                    .paymentMethod(request.getPaymentMethod())
                    .amount(request.getTotalAmount())
                    .refundedAmount(BigDecimal.ZERO)
                    .status(PaymentStatus.PENDING)
                    .build();
        }

        BookingResponse booking;
        try {
            booking = bookingServiceClient.paymentSuccess(payment.getBookingId());
            if (booking.getUserId() != null && !booking.getUserId().equals(userId)) {
                throw new IllegalArgumentException("Booking does not belong to this user");
            }
            if (booking.getTotalAmount() != null &&
                    booking.getTotalAmount().compareTo(request.getTotalAmount()) != 0) {
                throw new IllegalArgumentException("Payment amount does not match booking amount");
            }

            payment.setPlaceId(booking.getPlaceId());
            payment.setAmount(booking.getTotalAmount());

            if (Boolean.TRUE.equals(booking.getWaitlistBooking()) &&
                    booking.getWaitlistEntryId() != null) {
                payment = paymentRepository.save(payment);
                inventoryServiceClient.paymentSuccess(
                        internalSecret,
                        booking.getWaitlistEntryId(),
                        payment.getPaymentId(),
                        payment.getAmount());
            }

            payment.setStatus(PaymentStatus.SUCCESS);
            payment = paymentRepository.save(payment);
        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException("Booking not found: " + payment.getBookingId());
        } catch (FeignException.Conflict ex) {
            throw new IllegalStateException("Booking is not awaiting payment");
        }

        return toResponse(payment, booking);
    }

    @Override
    public RevenueResponse getPlaceRevenue(UUID placeId) {
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = today.atStartOfDay();
        LocalDateTime startOfWeek = today.minusDays(today.getDayOfWeek().getValue() - 1).atStartOfDay();
        LocalDateTime startOfMonth = today.withDayOfMonth(1).atStartOfDay();

        return RevenueResponse.builder()
                .placeId(placeId)
                .dailyRevenue(paymentRepository.sumRevenueSince(placeId, startOfDay))
                .weeklyRevenue(paymentRepository.sumRevenueSince(placeId, startOfWeek))
                .monthlyRevenue(paymentRepository.sumRevenueSince(placeId, startOfMonth))
                .build();
    }

//    @Override
//    public PaymentResponse adminConfirmPayment(Long adminUserId, UUID bookingId) {
//        Payment payment = paymentRepository.findByBookingId(bookingId)
//                .orElseThrow(() -> new IllegalStateException("No pending payment exists for this booking"));
//
//        if (payment.getStatus() == PaymentStatus.SUCCESS) {
//            return toResponse(payment, null);
//        }
//        if (payment.getStatus() != PaymentStatus.PENDING) {
//            throw new IllegalStateException("Payment is already " + payment.getStatus());
//        }
//
//        BookingResponse booking;
//        try {
//            booking = bookingServiceClient.adminConfirm(bookingId);
//        } catch (FeignException.NotFound ex) {
//            throw new IllegalArgumentException("Booking not found: " + bookingId);
//        } catch (FeignException.Conflict ex) {
//            throw new IllegalStateException("Booking is no longer pending or its payment window has expired");
//        }
//
//        payment.setStatus(PaymentStatus.SUCCESS);
//        payment.setConfirmedByAdminUserId(adminUserId);
//        return toResponse(paymentRepository.save(payment), booking);
//    }

    @Override
    public void refund(UUID paymentId, BigDecimal amount) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));

        if (payment.getStatus() != PaymentStatus.SUCCESS &&
                payment.getStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new IllegalStateException("Only successful payments can be refunded");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero");
        }

        BigDecimal refunded = payment.getRefundedAmount() == null
                ? BigDecimal.ZERO : payment.getRefundedAmount();
        if (refunded.compareTo(amount) >= 0) {
            return;
        }
        BigDecimal newRefunded = refunded.add(amount);
        if (newRefunded.compareTo(payment.getAmount()) > 0) {
            throw new IllegalArgumentException("Refund cannot exceed payment amount");
        }

        payment.setRefundedAmount(newRefunded);
        payment.setStatus(newRefunded.compareTo(payment.getAmount()) == 0
                ? PaymentStatus.REFUNDED
                : PaymentStatus.PARTIALLY_REFUNDED);
        paymentRepository.save(payment);
    }

    private PaymentResponse toResponse(Payment payment, BookingResponse booking) {
        return PaymentResponse.builder()
                .paymentId(payment.getPaymentId())
                .bookingId(payment.getBookingId())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .booking(booking)
                .createdAt(payment.getCreatedAt())
                .confirmedByAdminUserId(payment.getConfirmedByAdminUserId())
                .build();
    }
}
