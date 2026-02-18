package com.shikshaSwap.Shiksha.Swap.identity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shikshaSwap.Shiksha.Swap.booking.model.Subject;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@NoArgsConstructor
public class TeachingProfile {

    @Id
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private User user;

    @Column(length = 500) // URLs can be longer than the default 255
    private String demoVideoUrl;

    @Column(nullable = true)
    private String qualification;

    @Lob // Specifically for long text like a Bibliography or Bio
    @Column(columnDefinition = "TEXT")
    private String bibliography;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "5.0")
    @Column(nullable = true)
    private float rating = 0.0f; // Default to 0.0

    @ManyToMany
    @JoinTable(
            name = "tutor_subjects",
            joinColumns = @JoinColumn(name = "tutor_id"),
            inverseJoinColumns = @JoinColumn(name = "subject_id")
    )
    private Set<Subject> taughtSubjects = new HashSet<>();
}