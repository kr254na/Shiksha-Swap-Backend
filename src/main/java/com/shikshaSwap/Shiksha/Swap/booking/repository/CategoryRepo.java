package com.shikshaSwap.Shiksha.Swap.booking.repository;

import com.shikshaSwap.Shiksha.Swap.booking.model.CourseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CategoryRepo extends JpaRepository<CourseCategory, Long> {
    Optional<CourseCategory> findByNameIgnoreCase(String name);
}