package com.shikshaSwap.Shiksha.Swap.identity.dto;

import com.shikshaSwap.Shiksha.Swap.identity.enums.Role;
import com.shikshaSwap.Shiksha.Swap.identity.model.TeachingProfile;
import java.time.LocalDate;

public record UserResponse(
    String firstName,
    String lastName,
    String username,
    String gender,
    LocalDate dob,
    Role role,
    TeachingProfile teachingProfile,
    String profilePicUrl
){}