package com.shikshaSwap.Shiksha.Swap.booking.model;

import com.shikshaSwap.Shiksha.Swap.identity.model.User;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "tutor_bids")
@Data
public class TutorBid {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inquiry_id")
    private StudentInquiry inquiry;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutor_id")
    private User tutor;
    private Double bidPrice;
    private Double recommendedPrice;
    private boolean isSelected = false;
    private boolean isPaid = false;
    private LocalDateTime createdAt;
    private LocalDateTime selectedAt;
}