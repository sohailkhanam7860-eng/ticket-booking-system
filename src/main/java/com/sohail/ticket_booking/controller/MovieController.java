package com.sohail.ticket_booking.controller;

import com.sohail.ticket_booking.dto.CreateMovieRequest;
import com.sohail.ticket_booking.entity.Movie;
import com.sohail.ticket_booking.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;

    public MovieController(MovieService movieService) {
        this.movieService = movieService;
    }

    @PostMapping
    public Movie addMovie(@Valid @RequestBody CreateMovieRequest request) {
        return movieService.addMovie(request);
    }

    @GetMapping
    public List<Movie> getAllMovies() {
        return movieService.getAllMovies();
    }
}