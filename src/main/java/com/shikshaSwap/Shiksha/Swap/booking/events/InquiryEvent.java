package com.shikshaSwap.Shiksha.Swap.booking.events;

public record InquiryEvent(
        String recipientEmail,
        String tutorName,
        String topic,
        Double price,
        boolean isInstant
) {}