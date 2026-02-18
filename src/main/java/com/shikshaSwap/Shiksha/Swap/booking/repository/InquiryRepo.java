package com.shikshaSwap.Shiksha.Swap.booking.repository;

import com.shikshaSwap.Shiksha.Swap.booking.dto.TutorFeedResponse;
import com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus;
import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import com.shikshaSwap.Shiksha.Swap.booking.model.StudentInquiry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InquiryRepo extends JpaRepository<StudentInquiry, Long> {

    @Query("SELECT i FROM StudentInquiry i WHERE i.status = 'OPEN' " +
            "AND (:subjectIds IS NULL OR i.subject.id IN :subjectIds) " +
            "AND (:mode IS NULL OR i.mode = :mode) " +
            "AND (:isInstant IS NULL OR i.isInstant = :isInstant) " +
            "AND (:minPrice IS NULL OR i.studentProposedPrice >= :minPrice) " +
            "AND (:maxDuration IS NULL OR i.durationInMinutes <= :maxDuration) " +
            "AND (:prefDate IS NULL OR CAST(i.preferredTime AS date) = :prefDate) " +
            "AND (:keyword IS NULL OR LOWER(i.topic) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR LOWER(i.subject.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<StudentInquiry> findWithFilters(
            @Param("subjectIds") List<Long> subjectIds,
            @Param("keyword") String keyword,
            @Param("mode") LectureMode mode,
            @Param("minPrice") Double minPrice,
            @Param("isInstant") Boolean isInstant,
            @Param("maxDuration") Integer maxDuration,
            @Param("prefDate") LocalDate prefDate,
            Pageable pageable);

    /**
     * Finds all inquiries belonging to a specific student.
     * Used for the student's "My Requests" screen in Flutter.
     */
    List<StudentInquiry> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    boolean existsByStudentIdAndSubjectIdAndStatus(Long studentId, Long subjectId, InquiryStatus inquiryStatus);

    @Query("SELECT COUNT(i) > 0 FROM StudentInquiry i WHERE i.student.id = :userId " +
            "AND i.status IN (com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus.OPEN, " +
            "com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus.SELECTION_IN_PROGRESS) " +
            "AND (cast(:newStart as LocalDateTime) < (i.preferredTime + i.durationInMinutes minute)) " +
            "AND ((cast(:newStart as LocalDateTime) + cast(:newDuration as int) minute) > i.preferredTime)")
    boolean hasPendingInquiryAsLearner(@Param("userId") Long userId,
                                       @Param("newStart") LocalDateTime newStart,
                                       @Param("newDuration") Integer newDuration);
    List<StudentInquiry> findAllByStatusInAndPreferredTimeBefore(
            List<InquiryStatus> statuses,
            LocalDateTime time
    );
}