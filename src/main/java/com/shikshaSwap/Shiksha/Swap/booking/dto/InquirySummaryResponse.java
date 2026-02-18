package com.shikshaSwap.Shiksha.Swap.booking.dto;

import com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus;
import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import java.time.LocalDateTime;

public record InquirySummaryResponse(
        Long id,
        String subjectName,
        String topic,
        InquiryStatus status,
        LocalDateTime sessionTime,
        Integer durationInMinutes,
        Double proposedPrice,
        boolean isInstant,
        LectureMode mode,
        LocalDateTime createdAt,
        int totalBids
) {}