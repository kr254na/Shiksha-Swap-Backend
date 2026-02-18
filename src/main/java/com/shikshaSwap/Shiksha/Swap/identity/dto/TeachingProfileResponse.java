package com.shikshaSwap.Shiksha.Swap.identity.dto;

public record TeachingProfileResponse(
        String qualification,
        String bibliography,
        String demoVideoUrl,
        float rating
) {}