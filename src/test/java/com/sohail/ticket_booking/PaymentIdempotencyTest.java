package com.sohail.ticket_booking;

import com.sohail.ticket_booking.entity.*;
import com.sohail.ticket_booking.repository.*;
import com.sohail.ticket_booking.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PaymentIdempotencyTest {

    @Autowired PaymentService paymentService;
    @Autowired PaymentRepository paymentRepository;
    @Autowired BookingRepository bookingRepository;
    @Autowired SeatRepository seatRepository;
    @Autowired ShowRepository showRepository;
    @Autowired MovieRepository movieRepository;
    @Autowired UserRepository userRepository;

    private Long userId;
    private Long bookingId;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
        bookingRepository.deleteAll();
        seatRepository.deleteAll();
        showRepository.deleteAll();
        movieRepository.deleteAll();
        userRepository.deleteAll();

        Movie movie = new Movie();
        movie.setTitle("Test Movie");
        movie.setGenre("Action");
        movie.setLanguage("English");
        movie.setDurationMinutes(120);
        movie = movieRepository.save(movie);

        Show show = new Show();
        show.setMovie(movie);
        show.setScreenName("Screen 1");
        show.setShowTime(LocalDateTime.now().plusDays(1));
        show.setPrice(250.0);
        show.setTotalSeats(1);
        show = showRepository.save(show);

        Seat seat = new Seat();
        seat.setShow(show);
        seat.setSeatNumber("S1");
        seat.setStatus(SeatStatus.BOOKED);
        seat = seatRepository.save(seat);

        User user = new User();
        user.setName("Payer");
        user.setEmail("payer@test.com");
        user = userRepository.save(user);
        userId = user.getId();

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setSeats(new ArrayList<>(List.of(seat)));
        booking.setTotalAmount(250.0);
        booking.setBookedAt(LocalDateTime.now());
        booking.setStatus(BookingStatus.PENDING);
        bookingId = bookingRepository.save(booking).getId();
    }

    @Test
    void paying_twice_with_same_key_creates_one_payment() {
        Payment first = paymentService.pay(userId, bookingId, "key-1");
        Payment second = paymentService.pay(userId, bookingId, "key-1");

        assertEquals(first.getId(), second.getId());
        assertEquals(1, paymentRepository.count());
        assertEquals(BookingStatus.CONFIRMED,
                bookingRepository.findById(bookingId).orElseThrow().getStatus());
    }

    @Test
    void twenty_parallel_payments_with_same_key_create_one_payment() throws Exception {
        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Long>> results = new ArrayList<>();

        for (int i = 0; i < threads; i++) {
            results.add(pool.submit(() -> {
                start.await();
                return paymentService.pay(userId, bookingId, "key-parallel").getId();
            }));
        }
        start.countDown();

        Set<Long> paymentIds = new HashSet<>();
        for (Future<Long> f : results) {
            paymentIds.add(f.get(60, TimeUnit.SECONDS));
        }
        pool.shutdown();

        assertEquals(1, paymentIds.size(), "All requests must return the same payment");
        assertEquals(1, paymentRepository.count(), "Only one payment row");
    }
}