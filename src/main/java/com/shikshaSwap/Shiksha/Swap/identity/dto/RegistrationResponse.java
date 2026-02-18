package com.shikshaSwap.Shiksha.Swap.identity.dto;

public record RegistrationResponse(
        String firstName,
        String lastName,
        String username,
        String phone,
        String email
) {}
