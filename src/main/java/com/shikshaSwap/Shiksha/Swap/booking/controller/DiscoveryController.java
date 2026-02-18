package com.shikshaSwap.Shiksha.Swap.booking.controller;

import com.shikshaSwap.Shiksha.Swap.booking.service.DiscoveryService;
import com.shikshaSwap.Shiksha.Swap.common.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/discovery")
public class DiscoveryController {

    @Autowired
    private DiscoveryService discoveryService;

    @GetMapping("/categories")
    public ApiResponse<?> getCategories() {
        return ApiResponse.success(
                "Categories fetched successfully",
                discoveryService.findAllCategories()
        );
    }

    @GetMapping("/subjects")
    public ApiResponse<?> getSubjects() {
        return ApiResponse.success(
                "All subjects fetched successfully",
                discoveryService.findAllSubjects()
        );
    }

    @GetMapping("/categories/{id}/subjects")
    public ApiResponse<?> getSubjectsByCategory(@PathVariable Long id) {
        return ApiResponse.success(
                "Subjects for category " + id + " fetched successfully",
                discoveryService.findByCategoryId(id)
        );
    }
}