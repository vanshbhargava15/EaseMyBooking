package com.easemybooking.paymentservice.service;

import com.easemybooking.paymentservice.dto.PaymentRequest;
import com.easemybooking.paymentservice.dto.PaymentResponse;
import com.easemybooking.paymentservice.dto.RevenueResponse;

import java.util.UUID;
import java.math.BigDecimal;

public interface PaymentService {
    PaymentResponse pay(Long userId, PaymentRequest request);
    RevenueResponse getPlaceRevenue(UUID placeId);
    void refund(UUID paymentId, BigDecimal amount);

    // Admin path -- adminUserId is recorded on the Payment for audit
    // purposes; the actual authorization check happened at the controller
    // (@PreAuthorize) and again at booking-service's internal endpoint.
//    PaymentResponse adminConfirmPayment(Long adminUserId, UUID bookingId);
}
