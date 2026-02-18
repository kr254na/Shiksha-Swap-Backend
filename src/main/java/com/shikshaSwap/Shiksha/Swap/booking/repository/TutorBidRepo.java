package com.shikshaSwap.Shiksha.Swap.booking.repository;

import com.shikshaSwap.Shiksha.Swap.booking.model.StudentInquiry;
import com.shikshaSwap.Shiksha.Swap.booking.model.TutorBid;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TutorBidRepo extends JpaRepository<TutorBid, Long> {
    boolean existsByInquiryIdAndTutorId(Long inquiryId, Long tutorId);
    List<TutorBid> findByInquiryId(Long inquiryId);
    List<TutorBid> findByIsSelectedTrue();
    @Transactional
    @Modifying
    void deleteByInquiryId(Long inquiryId);
    List<TutorBid> findByTutorIdOrderByCreatedAtDesc(Long tutorId);

    List<TutorBid> findByTutorIdAndIsSelectedTrue(Long tutorId);
}