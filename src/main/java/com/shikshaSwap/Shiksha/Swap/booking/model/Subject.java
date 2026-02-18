package com.shikshaSwap.Shiksha.Swap.booking.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "subjects")
@Data
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name; // e.g., "Java", "Physics", "General Studies"
    @ManyToOne
    @JoinColumn(name = "category_id")
    @JsonBackReference
    private CourseCategory category;
}