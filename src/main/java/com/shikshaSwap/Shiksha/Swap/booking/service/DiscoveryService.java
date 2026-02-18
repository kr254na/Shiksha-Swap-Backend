package com.shikshaSwap.Shiksha.Swap.booking.service;

import com.shikshaSwap.Shiksha.Swap.booking.exception.CategoryNotFoundException;
import com.shikshaSwap.Shiksha.Swap.booking.model.CourseCategory;
import com.shikshaSwap.Shiksha.Swap.booking.model.Subject;
import com.shikshaSwap.Shiksha.Swap.booking.repository.CategoryRepo;
import com.shikshaSwap.Shiksha.Swap.booking.repository.SubjectRepo;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DiscoveryService {

    private final CategoryRepo categoryRepo;
    private final SubjectRepo subjectRepo;

    public DiscoveryService(CategoryRepo categoryRepo, SubjectRepo subjectRepo) {
        this.categoryRepo = categoryRepo;
        this.subjectRepo = subjectRepo;
    }

    public List<CourseCategory> findAllCategories() {
        return categoryRepo.findAll();
    }

    public List<Subject> findAllSubjects() {
        return subjectRepo.findAll();
    }

    public List<Subject> findByCategoryId(Long categoryId) {

        categoryRepo.findById(categoryId)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found with id: " + categoryId));
        return subjectRepo.findByCategoryId(categoryId);
    }
}
