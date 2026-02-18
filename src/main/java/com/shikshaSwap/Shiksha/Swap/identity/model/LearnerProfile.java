package com.shikshaSwap.Shiksha.Swap.identity.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
public class LearnerProfile {
    @Id
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    @Size(max = 500, message = "Lead quality notes are too long")
    private String leadQuality;
}