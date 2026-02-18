package com.shikshaSwap.Shiksha.Swap.identity.dto;

import jakarta.validation.constraints.Size;

public record TeachingProfileRequest(
        @Size(max = 255)
        String qualification,
        @Size(min = 50, message = "Bibliography should be at least 50 characters")
        String bibliography
) {}