package com.shikshaSwap.Shiksha.Swap.booking.repository;

import com.shikshaSwap.Shiksha.Swap.booking.model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubjectRepo extends JpaRepository<Subject, Long> {

    //Finds all subjects belonging to a specific category
    List<Subject> findByCategoryId(Long categoryId);

}