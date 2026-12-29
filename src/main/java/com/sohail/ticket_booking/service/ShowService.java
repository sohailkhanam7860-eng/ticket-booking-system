package com.sohail.ticket_booking.service;

import com.sohail.ticket_booking.entity.Movie;
import com.sohail.ticket_booking.entity.Seat;
import com.sohail.ticket_booking.entity.Show;
import com.sohail.ticket_booking.repository.MovieRepository;
import com.sohail.ticket_booking.repository.SeatRepository;
import com.sohail.ticket_booking.repository.ShowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final SeatRepository seatRepository;

    public ShowService(ShowRepository showRepository,
                       MovieRepository movieRepository,
                       SeatRepository seatRepository) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public Show addShow(Show show) {
        Long movieId = show.getMovie().getId();
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new RuntimeException("Movie not found: " + movieId));
        show.setMovie(movie);
        Show savedShow = showRepository.save(show);

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= savedShow.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setShow(savedShow);
            seat.setSeatNumber("S" + i);
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        return savedShow;
    }

    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    public List<Show> getShowsByMovie(Long movieId) {
        return showRepository.findByMovieId(movieId);
    }
}