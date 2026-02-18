package com.shikshaSwap.Shiksha.Swap.booking.dto;

import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import java.time.LocalDateTime;

public record StudentBookingResponse(
        Long bookingId,
        Long tutorId,
        String tutorName,
        String tutorEmail,
        String tutorPhone,
        String tutorProfilePic,
        String subjectName,
        String topic,
        LocalDateTime sessionTime,
        Integer durationInMinutes,
        Double price,
        LectureMode mode,
        String status
) {}