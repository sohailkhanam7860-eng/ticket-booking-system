package com.sohail.ticket_booking.service;

import com.sohail.ticket_booking.entity.*;
import com.sohail.ticket_booking.exception.SeatAlreadyBookedException;
import com.sohail.ticket_booking.repository.*;
import com.sohail.ticket_booking.exception.BadRequestException;

//import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import com.sohail.ticket_booking.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;

    public BookingService(BookingRepository bookingRepository,
                          UserRepository userRepository,
                          ShowRepository showRepository,
                          SeatRepository seatRepository) {
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public Booking bookSeats(Long userId, Long showId, List<Long> seatIds) {
        User user = userRepository.findById(userId)
                //.orElseThrow(() -> new RuntimeException("User not found: " + userId));
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        Show show = showRepository.findById(showId)
                //.orElseThrow(() -> new RuntimeException("Show not found: " + showId));
                .orElseThrow(() -> new NotFoundException("Show not found: " + showId));
        // List<Seat> seats = seatRepository.findAllById(seatIds);
       List<Seat> seats = seatRepository.findAllByIdForUpdate(seatIds);
        if (seats.size() != seatIds.size()) {
            // throw new RuntimeException("Some seats not found");
            throw new NotFoundException("Some seats not found");
        }
 

        for (Seat seat : seats) {
            if (!seat.getShow().getId().equals(showId)) {
               // throw new RuntimeException("Seat " + seat.getSeatNumber() + " is not in this show");
               throw new BadRequestException("Seat " + seat.getSeatNumber() + " is not in this show");
            }
            if (seat.getStatus() == SeatStatus.BOOKED) {
               // throw new RuntimeException("Seat " + seat.getSeatNumber() + " already booked");
               throw new SeatAlreadyBookedException("Seat " + seat.getSeatNumber() + " already booked");
            }
            seat.setStatus(SeatStatus.BOOKED);
        }
        seatRepository.saveAll(seats);

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setSeats(seats);
        booking.setTotalAmount(show.getPrice() * seats.size());
        booking.setBookedAt(LocalDateTime.now());
        return bookingRepository.save(booking);
    }


        @Transactional
    public int releaseExpiredBookings(long holdMinutes) {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(holdMinutes);
        List<Booking> expired = bookingRepository
                .findByStatusAndBookedAtBefore(BookingStatus.PENDING, cutoff);

        for (Booking booking : expired) {
            List<Long> seatIds = booking.getSeats().stream().map(Seat::getId).toList();
            if (!seatIds.isEmpty()) {
                List<Seat> seats = seatRepository.findAllByIdForUpdate(seatIds);
                for (Seat seat : seats) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                }
                seatRepository.saveAll(seats);
            }
            bookingRepository.delete(booking);
        }
        return expired.size();
    }
}