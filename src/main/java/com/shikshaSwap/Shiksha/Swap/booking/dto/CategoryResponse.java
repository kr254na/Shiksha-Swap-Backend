package com.shikshaSwap.Shiksha.Swap.booking.dto;

import java.util.List;

public class CategoryResponse {
    private Long categoryId;
    private String categoryName;
    private List<SubjectResponse> subjects;

    public CategoryResponse(Long categoryId, String categoryName,
                            List<SubjectResponse> subjects) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.subjects = subjects;
    }
}
