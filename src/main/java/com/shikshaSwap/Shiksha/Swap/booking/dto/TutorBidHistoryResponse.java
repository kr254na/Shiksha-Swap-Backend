package com.shikshaSwap.Shiksha.Swap.booking.dto;

import java.time.LocalDateTime;

public record TutorBidHistoryResponse(
        Long bidId,
        Long inquiryId,
        String topic,
        String subjectName,
        Double studentProposedPrice,
        Double myBidPrice,
        String inquiryStatus,
        boolean isSelected,
        LocalDateTime createdAt
) {}
