package com.sohail.ticket_booking.repository;

import com.sohail.ticket_booking.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    
}
