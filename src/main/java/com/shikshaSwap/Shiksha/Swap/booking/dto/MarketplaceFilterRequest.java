package com.shikshaSwap.Shiksha.Swap.booking.dto;

import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import java.time.LocalDate;
import java.util.List;

public record MarketplaceFilterRequest(
        List<Long> subjectIds,
        String keyword,
        LectureMode mode,
        Double minPrice,
        Boolean isInstant,
        Integer maxDuration,
        LocalDate preferredDate
) {}