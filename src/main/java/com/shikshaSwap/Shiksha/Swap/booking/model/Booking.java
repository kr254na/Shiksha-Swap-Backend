package com.shikshaSwap.Shiksha.Swap.booking.model;

import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "learner_id", nullable = false)
    private User learner;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutor_id", nullable = false)
    private User tutor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    @Column(nullable = false)
    private String bookingTopic;
    private Double studentProposedPrice;
    private Double tutorFinalPrice;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LectureMode lectureMode;
    @Column(nullable = false)
    private Integer durationInMinutes;
    @Column(nullable = false)
    private LocalDateTime sessionTime;
    private LocalDateTime createdAt = LocalDateTime.now();
}