package com.shikshaSwap.Shiksha.Swap.booking.model;

import com.shikshaSwap.Shiksha.Swap.booking.enums.InquiryStatus;
import com.shikshaSwap.Shiksha.Swap.booking.enums.LectureMode;
import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "tutor_inquiries")
@Data
public class StudentInquiry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;
    private String topic;
    private LocalDateTime preferredTime;
    private Integer durationInMinutes;
    private Double studentProposedPrice;
    @Enumerated(EnumType.STRING)
    private LectureMode mode;
    @Enumerated(EnumType.STRING)
    private InquiryStatus status = InquiryStatus.OPEN;
    private LocalDateTime createdAt = LocalDateTime.now();
    private boolean isInstant;
}