package com.sohail.ticket_booking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long bookingId;
    private Long userId;

    @Column(name = "idempotency_key", nullable = false, unique = true)
    private String idempotencyKey;

    private double amount;
    private String status;
    private LocalDateTime paidAt;
}