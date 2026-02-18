package com.shikshaSwap.Shiksha.Swap.identity.dto;

import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;

public record LoginResponse(
        String token,
        String username,
        Role role,
        String profilePicUrl
) {}
