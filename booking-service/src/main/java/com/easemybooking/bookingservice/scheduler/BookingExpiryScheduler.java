package com.easemybooking.bookingservice.scheduler;

import com.easemybooking.bookingservice.entity.Booking;
import com.easemybooking.bookingservice.entity.BookingStatus;
import com.easemybooking.bookingservice.repository.BookingRepository;
import com.easemybooking.bookingservice.service.BookingServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class BookingExpiryScheduler {
    private final BookingRepository bookingRepository;
    private final BookingServiceImpl bookingService;

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void expirePendingBookings() {
        List<Booking> expired = bookingRepository.findByBookingStatusAndPaymentExpiresAtBeforeAndWaitlistBookingFalse(BookingStatus.PENDING, LocalDateTime.now());
        expired.forEach(bookingService::expirePendingBooking);
    }
}
