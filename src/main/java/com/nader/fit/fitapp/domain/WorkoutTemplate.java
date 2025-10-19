package com.nader.fit.fitapp.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.Instant;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Entity
@Table(name = "workout_templates", indexes = {
        @Index(name = "idx_workout_templates_user", columnList = "user_id")
})
@SQLDelete(sql = "UPDATE workout_templates SET deleted_at = now() WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class WorkoutTemplate {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "user_id", nullable = false, length = 191)
    private String userId;

    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 1000)
    private String description;

    // JSON structure describing exercises and optional sets
    @Column(name = "exercises_json", columnDefinition = "jsonb", nullable = false)
    private String exercisesJson;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @PrePersist
    public void prePersist() {
        var now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}