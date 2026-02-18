package com.shikshaSwap.Shiksha.Swap.booking.dto;

import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import java.time.LocalDateTime;

public record TutorFeedResponse(
        Long inquiryId,
        String studentName,
        String subjectName,
        String topic,
        LocalDateTime preferredTime,
        Integer durationInMinutes,
        Double studentProposedPrice,
        Double recommendedPrice,
        LectureMode mode,
        LocalDateTime createdAt,
        boolean isInstant
) {}