package com.shikshaSwap.Shiksha.Swap.booking.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TutorBidRequest(
        @NotNull(message = "Proposed price is required")
        @Positive(message = "Price must be greater than zero")
        Double proposedPrice
) {}