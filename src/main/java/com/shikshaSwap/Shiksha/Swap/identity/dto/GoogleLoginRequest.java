package com.shikshaSwap.Shiksha.Swap.identity.dto;

import jakarta.validation.constraints.NotBlank;

public record GoogleLoginRequest(
        @NotBlank String idToken
) {}