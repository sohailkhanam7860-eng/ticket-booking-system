package com.sohail.ticket_booking.controller;

import com.sohail.ticket_booking.dto.SeatResponse;
import com.sohail.ticket_booking.repository.SeatRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/shows")
public class SeatController {

    private final SeatRepository seatRepository;

    public SeatController(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @GetMapping("/{showId}/seats")
    public List<SeatResponse> getSeats(@PathVariable Long showId) {
        return seatRepository.findByShowIdOrderById(showId).stream()
                .map(SeatResponse::from)
                .toList();
    }
}