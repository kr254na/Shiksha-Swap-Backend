package com.shikshaSwap.Shiksha.Swap.booking.dto;

import java.time.LocalDateTime;

public record StudentWaitingListResponse(
        Long bidId,
        Double bidPrice,
        Long tutorId,
        String tutorFirstName,
        String tutorLastName,
        String tutorProfilePicUrl, // For the Flutter UI
        LocalDateTime createdAt
) {}