package com.shikshaSwap.Shiksha.Swap.booking.dto;

public record TutorBidResponse(
        Long bidId,
        Long inquiryId,
        Double bidPrice,
        String status,
        String message
) {}