package com.shikshaSwap.Shiksha.Swap.booking.dto;

import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import java.time.LocalDateTime;

public record TutorBookingResponse(
        Long bookingId,
        Long studentId,
        String studentName,
        String studentEmail,
        String studentPhone,
        String studentProfilePic,
        String subjectName,
        String topic,
        LocalDateTime sessionTime,
        Integer durationInMinutes,
        Double earnings,
        LectureMode mode,
        String status
) {}