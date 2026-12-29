package com.sohail.ticket_booking.service;

import com.sohail.ticket_booking.entity.Booking;
import com.sohail.ticket_booking.entity.BookingStatus;
import com.sohail.ticket_booking.entity.Payment;
import com.sohail.ticket_booking.exception.BadRequestException;
import com.sohail.ticket_booking.exception.NotFoundException;
import com.sohail.ticket_booking.repository.BookingRepository;
import com.sohail.ticket_booking.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final long holdMinutes;

    public PaymentService(PaymentRepository paymentRepository,
                          BookingRepository bookingRepository,
                          @Value("${booking.hold-minutes}") long holdMinutes) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.holdMinutes = holdMinutes;
    }

    @Transactional
    public Payment pay(Long userId, Long bookingId, String idempotencyKey) {
        // 1. Seen this key before? Return the saved result, no new charge.
        Payment existing = paymentRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            return replay(existing, userId, bookingId);
        }

        // 2. Lock the booking so two payments for it take turns.
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new NotFoundException("Booking not found: " + bookingId));
        if (!booking.getUser().getId().equals(userId)) {
            throw new NotFoundException("Booking not found: " + bookingId);
        }

        // 3. Check again: a parallel request with the same key may have just finished.
        existing = paymentRepository.findByIdempotencyKey(idempotencyKey).orElse(null);
        if (existing != null) {
            return replay(existing, userId, bookingId);
        }

        // 4. Business rules.
        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            throw new BadRequestException("Booking is already paid");
        }
        if (booking.getBookedAt().isBefore(LocalDateTime.now().minusMinutes(holdMinutes))) {
            throw new BadRequestException("Seat hold expired, please book again");
        }

        // 5. Mock charge: always succeeds. Save the payment and confirm the booking.
        Payment payment = new Payment();
        payment.setBookingId(bookingId);
        payment.setUserId(userId);
        payment.setIdempotencyKey(idempotencyKey);
        payment.setAmount(booking.getTotalAmount());
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());

        booking.setStatus(BookingStatus.CONFIRMED);
        bookingRepository.save(booking);
        return paymentRepository.save(payment);
    }

    private Payment replay(Payment payment, Long userId, Long bookingId) {
        if (!payment.getUserId().equals(userId) || !payment.getBookingId().equals(bookingId)) {
            throw new BadRequestException("Idempotency key was already used for a different request");
        }
        return payment;
    }
}