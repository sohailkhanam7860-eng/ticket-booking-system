package com.sohail.ticket_booking.controller;

import com.sohail.ticket_booking.dto.CreateShowRequest;
import com.sohail.ticket_booking.entity.Show;
import com.sohail.ticket_booking.service.ShowService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping
    public Show addShow(@Valid @RequestBody CreateShowRequest request) {
        return showService.addShow(request);
    }

    @GetMapping
    public List<Show> getAllShows() {
        return showService.getAllShows();
    }

    @GetMapping("/movie/{movieId}")
    public List<Show> getShowsByMovie(@PathVariable Long movieId) {
        return showService.getShowsByMovie(movieId);
    }
}