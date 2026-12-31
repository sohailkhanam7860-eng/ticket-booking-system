package com.sohail.ticket_booking.service;

import com.sohail.ticket_booking.entity.Movie;
import com.sohail.ticket_booking.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import com.sohail.ticket_booking.dto.CreateMovieRequest;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {

    private final MovieRepository movieRepository;

    public Movie addMovie(CreateMovieRequest request) {
    Movie movie = new Movie();
    movie.setTitle(request.title().trim());
    movie.setGenre(request.genre().trim());
    movie.setLanguage(request.language().trim());
    movie.setDurationMinutes(request.durationMinutes());
    return movieRepository.save(movie);
}

    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public Movie getMovieById(Long id) {
    return movieRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Movie not found"));
    }

    public void deleteMovie(Long id) {
    movieRepository.deleteById(id);
}

}
