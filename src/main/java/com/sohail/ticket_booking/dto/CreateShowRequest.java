package com.sohail.ticket_booking.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record CreateShowRequest(
        @NotNull @Positive Long movieId,
        @NotBlank String screenName,
        @NotNull @Future LocalDateTime showTime,
        @DecimalMin(value = "0.01") double price,
        @NotNull @Min(1) @Max(500) Integer totalSeats) {
}