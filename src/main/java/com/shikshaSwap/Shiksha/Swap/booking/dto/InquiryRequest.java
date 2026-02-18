package com.shikshaSwap.Shiksha.Swap.booking.dto;

import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

public record InquiryRequest(
        @NotNull(message = "Subject ID is required")
        Long subjectId,
        @NotBlank(message = "Topic cannot be empty")
        @Size(max = 255, message = "Topic is too long")
        String topic,
        @NotNull(message = "Session time is required")
        @Future(message = "Session time must be in the future")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDateTime sessionTime,
        @NotNull(message = "Duration is required")
        @Min(value = 15, message = "Minimum duration is 15 minutes")
        @Max(value = 300, message = "Maximum duration is 5 hours")
        Integer durationInMinutes,
        @NotNull(message = "Preferred price is required")
        @Positive(message = "Price must be greater than zero")
        Double studentProposedPrice,
        @NotNull(message = "Lecture mode (ONLINE/OFFLINE) is required")
        @Valid
        LectureMode mode,
        @NotNull(message = "Please specify if lecture is innstant or not")
        boolean isInstant
) {}