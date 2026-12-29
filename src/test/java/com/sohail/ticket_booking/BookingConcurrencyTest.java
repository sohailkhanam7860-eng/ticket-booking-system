package com.sohail.ticket_booking;

import com.sohail.ticket_booking.entity.*;
import com.sohail.ticket_booking.exception.SeatAlreadyBookedException;
import com.sohail.ticket_booking.repository.*;
import com.sohail.ticket_booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.junit.jupiter.api.RepeatedTest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BookingConcurrencyTest {

    @Autowired BookingService bookingService;
    @Autowired BookingRepository bookingRepository;
    @Autowired SeatRepository seatRepository;
    @Autowired ShowRepository showRepository;
    @Autowired MovieRepository movieRepository;
    @Autowired UserRepository userRepository;

    @BeforeEach
    void cleanDatabase() {
        bookingRepository.deleteAll();
        seatRepository.deleteAll();
        showRepository.deleteAll();
        movieRepository.deleteAll();
        userRepository.deleteAll();
    }

    @RepeatedTest(10)
    void only_one_of_500_users_can_book_the_same_seat() throws Exception {
        int users = 500;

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
        seat.setStatus(SeatStatus.AVAILABLE);
        seat = seatRepository.save(seat);

        List<User> userList = new ArrayList<>();
        for (int i = 0; i < users; i++) {
            User u = new User();
            u.setName("User " + i);
            u.setEmail("user" + i + "@test.com");
            userList.add(u);
        }
        List<Long> userIds = userRepository.saveAll(userList).stream().map(User::getId).toList();

        Long showId = show.getId();
        Long seatId = seat.getId();

        AtomicInteger success = new AtomicInteger();
        AtomicInteger alreadyBooked = new AtomicInteger();
        AtomicInteger otherErrors = new AtomicInteger();

        ExecutorService pool = Executors.newFixedThreadPool(users);
        CountDownLatch ready = new CountDownLatch(users);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(users);

        for (Long userId : userIds) {
            pool.submit(() -> {
                try {
                    ready.countDown();
                    start.await();
                    bookingService.bookSeats(userId, showId, List.of(seatId));
                    success.incrementAndGet();
                } catch (SeatAlreadyBookedException e) {
                    alreadyBooked.incrementAndGet();
                } catch (Exception e) {
                    otherErrors.incrementAndGet();
                    System.out.println("Unexpected: " + e);
                } finally {
                    done.countDown();
                }
            });
        }

        ready.await();
        start.countDown();
        boolean finished = done.await(120, TimeUnit.SECONDS);
        pool.shutdown();

        assertTrue(finished, "Not all requests finished in time");
        assertEquals(1, success.get(), "Exactly one user should win the seat");
        assertEquals(users - 1, alreadyBooked.get(), "Everyone else should get 'already booked'");
        assertEquals(0, otherErrors.get(), "No unexpected errors");
        assertEquals(1, bookingRepository.count(), "Exactly one booking row");
        assertEquals(SeatStatus.BOOKED, seatRepository.findById(seatId).orElseThrow().getStatus());
    }
}