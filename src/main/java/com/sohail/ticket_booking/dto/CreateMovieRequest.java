package com.sohail.ticket_booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateMovieRequest(
        @NotBlank String title,
        @NotBlank String genre,
        @NotBlank String language,
        @NotNull @Positive @Max(600) Integer durationMinutes) {
}