package com.shikshaSwap.Shiksha.Swap.booking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDateTime;

public record BookingRequest(
        @NotBlank(message = "Booking topic cannot be empty")
        String topic,
        String topicDescription,
        @NotNull(message = "Session time is required")
        @Future(message = "Session must be in the future")
        LocalDateTime sessionTime,
        @Positive(message = "Price must be greater than zero")
        Double proposedPrice
) {}