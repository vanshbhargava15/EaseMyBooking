package com.easemybooking.paymentservice.scheduler;

import com.easemybooking.paymentservice.entity.Payment;
import com.easemybooking.paymentservice.entity.PaymentStatus;
import com.easemybooking.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PaymentExpiryScheduler {
    private final PaymentRepository paymentRepository;
    @Value("${payment.expiry-minutes:9}")
    private long expiryMinutes;

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void expirePendingPayments() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(expiryMinutes);
        List<Payment> expired = paymentRepository.findByStatusAndCreatedAtBefore(PaymentStatus.PENDING, cutoff);
        expired.forEach(payment -> { payment.setStatus(PaymentStatus.FAILED); paymentRepository.save(payment); });
    }
}
