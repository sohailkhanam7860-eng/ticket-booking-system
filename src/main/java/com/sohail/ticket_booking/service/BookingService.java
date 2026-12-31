package com.sohail.ticket_booking.service;

import com.sohail.ticket_booking.entity.Booking;
import com.sohail.ticket_booking.entity.BookingStatus;
import com.sohail.ticket_booking.entity.Seat;
import com.sohail.ticket_booking.entity.SeatStatus;
import com.sohail.ticket_booking.entity.Show;
import com.sohail.ticket_booking.entity.User;
import com.sohail.ticket_booking.exception.BadRequestException;
import com.sohail.ticket_booking.exception.NotFoundException;
import com.sohail.ticket_booking.exception.SeatAlreadyBookedException;
import com.sohail.ticket_booking.repository.BookingRepository;
import com.sohail.ticket_booking.repository.SeatRepository;
import com.sohail.ticket_booking.repository.ShowRepository;
import com.sohail.ticket_booking.repository.UserRepository;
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
        if (seatIds == null || seatIds.isEmpty()
                || seatIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new BadRequestException("Valid seat IDs are required");
        }

        List<Long> sortedSeatIds = seatIds.stream()
                .distinct()
                .sorted()
                .toList();

        if (sortedSeatIds.size() != seatIds.size()) {
            throw new BadRequestException("Duplicate seat IDs are not allowed");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new NotFoundException("Show not found: " + showId));

        List<Seat> seats = seatRepository.findAllByIdForUpdate(sortedSeatIds);
        if (seats.size() != sortedSeatIds.size()) {
            throw new NotFoundException("Some seats not found");
        }

        for (Seat seat : seats) {
            if (!seat.getShow().getId().equals(showId)) {
                throw new BadRequestException(
                        "Seat " + seat.getSeatNumber() + " is not in this show");
            }
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new SeatAlreadyBookedException(
                        "Seat " + seat.getSeatNumber() + " already booked");
            }
        }

        for (Seat seat : seats) {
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
        List<Long> expiredIds = bookingRepository
                .findIdsByStatusAndBookedAtBefore(BookingStatus.PENDING, cutoff);

        int released = 0;

        for (Long bookingId : expiredIds) {
            Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                    .orElse(null);

            if (booking == null
                    || booking.getStatus() != BookingStatus.PENDING
                    || !booking.getBookedAt().isBefore(cutoff)) {
                continue;
            }

            List<Long> seatIds = booking.getSeats().stream()
                    .map(Seat::getId)
                    .distinct()
                    .sorted()
                    .toList();

            if (!seatIds.isEmpty()) {
                List<Seat> seats = seatRepository.findAllByIdForUpdate(seatIds);
                for (Seat seat : seats) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                }
                seatRepository.saveAll(seats);
            }

            bookingRepository.delete(booking);
            released++;
        }

        return released;
    }
}