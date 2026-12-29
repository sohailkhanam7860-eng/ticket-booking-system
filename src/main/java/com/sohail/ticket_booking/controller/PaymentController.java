package com.sohail.ticket_booking.controller;

import com.sohail.ticket_booking.entity.Payment;
import com.sohail.ticket_booking.entity.User;
import com.sohail.ticket_booking.exception.NotFoundException;
import com.sohail.ticket_booking.repository.UserRepository;
import com.sohail.ticket_booking.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final UserRepository userRepository;

    public PaymentController(PaymentService paymentService, UserRepository userRepository) {
        this.paymentService = paymentService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public PaymentResponse pay(@Valid @RequestBody PaymentRequest request,
                               @RequestHeader("Idempotency-Key") String idempotencyKey,
                               Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
        Payment payment = paymentService.pay(user.getId(), request.bookingId(), idempotencyKey);
        return new PaymentResponse(payment.getId(), payment.getBookingId(),
                payment.getAmount(), payment.getStatus(), payment.getPaidAt());
    }

    public record PaymentRequest(@NotNull Long bookingId) {
    }

    public record PaymentResponse(Long paymentId, Long bookingId, double amount,
                                  String status, LocalDateTime paidAt) {
    }
}