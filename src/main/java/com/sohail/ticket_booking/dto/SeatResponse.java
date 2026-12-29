
package com.sohail.ticket_booking.dto;

import com.sohail.ticket_booking.entity.Seat;
import com.sohail.ticket_booking.entity.SeatStatus;

public record SeatResponse(Long id, String seatNumber, SeatStatus status) {

    public static SeatResponse from(Seat seat) {
        return new SeatResponse(seat.getId(), seat.getSeatNumber(), seat.getStatus());
    }

    
} 