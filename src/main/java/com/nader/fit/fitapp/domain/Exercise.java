package com.nader.fit.fitapp.domain;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "exercises")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Exercise {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> instructions;

    @Type(JsonType.class)
    @Column(name = "muscle_groups", columnDefinition = "jsonb")
    private List<String> muscleGroups;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> equipment;

    @Column(nullable = false)
    private String difficulty;

    private String category;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "video_url")
    private String videoUrl;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> tips;

    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private List<String> variations;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public enum Difficulty {
        BEGINNER, INTERMEDIATE, ADVANCED
    }

    // Soft delete method
    public void markDeleted() {
        this.deletedAt = Instant.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}