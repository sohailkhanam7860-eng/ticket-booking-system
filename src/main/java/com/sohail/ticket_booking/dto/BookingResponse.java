package com.sohail.ticket_booking.dto;

import com.sohail.ticket_booking.entity.Booking;
import com.sohail.ticket_booking.entity.BookingStatus;
import com.sohail.ticket_booking.entity.Seat;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        String movieTitle,
        String screenName,
        LocalDateTime showTime,
        List<String> seats,
        double totalAmount,
        BookingStatus status,
        LocalDateTime bookedAt) {

    public static BookingResponse from(Booking booking) {
        return new BookingResponse(
                booking.getId(),
                booking.getShow().getMovie().getTitle(),
                booking.getShow().getScreenName(),
                booking.getShow().getShowTime(),
                booking.getSeats().stream().map(Seat::getSeatNumber).toList(),
                booking.getTotalAmount(),
                booking.getStatus(),
                booking.getBookedAt());
    }
}