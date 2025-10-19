package com.nader.fit.fitapp.domain;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "user_progress", indexes = {
        @Index(name = "idx_user_progress_user_ex", columnList = "user_id, exercise_id, recorded_at")
})
public class UserProgress {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "user_id", nullable = false, length = 191)
    private String userId;

    @Column(name = "exercise_id", nullable = false, length = 191)
    private String exerciseId;

    @Column(name = "best_weight_kg", precision = 10, scale = 2)
    private BigDecimal bestWeightKg;

    @Column(name = "best_reps")
    private Integer bestReps;

    @Column(name = "one_rm_estimate", precision = 10, scale = 2)
    private BigDecimal oneRmEstimate;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;

    @Column(name = "workout_id")
    private UUID workoutId;
}