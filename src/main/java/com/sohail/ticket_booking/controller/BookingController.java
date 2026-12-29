package com.sohail.ticket_booking.controller;

import com.sohail.ticket_booking.dto.BookingResponse;
import com.sohail.ticket_booking.entity.User;
import com.sohail.ticket_booking.exception.NotFoundException;
import com.sohail.ticket_booking.repository.UserRepository;
import com.sohail.ticket_booking.service.BookingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserRepository userRepository;

    public BookingController(BookingService bookingService, UserRepository userRepository) {
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public BookingResponse book(@Valid @RequestBody BookingRequest request,
                                Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new NotFoundException("User not found"));
        return BookingResponse.from(
                bookingService.bookSeats(user.getId(), request.showId(), request.seatIds()));
    }

    public record BookingRequest(
            @NotNull Long showId,
            @NotEmpty List<Long> seatIds) {
    }
}