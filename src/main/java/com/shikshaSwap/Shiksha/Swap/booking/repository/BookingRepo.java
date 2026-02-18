package com.shikshaSwap.Shiksha.Swap.booking.repository;

import com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import com.shikshaSwap.Shiksha.Swap.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface BookingRepo extends JpaRepository<Booking, Long> {

    List<Booking> findByTutorIdOrderBySessionTimeAsc(Long id);
    @Query("SELECT COUNT(b) > 0 FROM Booking b " +
            "WHERE (b.tutor.id = :userId OR b.learner.id = :userId) " +
            "AND (cast(:newStartTime as LocalDateTime) < (b.sessionTime + b.durationInMinutes minute)) " +
            "AND ((cast(:newStartTime as LocalDateTime) + cast(:newDuration as int) minute) > b.sessionTime)")
    boolean hasAnyConflict(@Param("userId") Long userId,
                           @Param("newStartTime") LocalDateTime newStartTime,
                           @Param("newDuration") Integer newDuration);
    List<Booking> findByLearnerIdOrderBySessionTimeAsc(Long id);
}