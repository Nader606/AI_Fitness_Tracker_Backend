package com.nader.fit.fitapp.dto;

import com.nader.fit.fitapp.domain.Exercise.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseResponse {
    private String id;
    private String name;
    private String description;
    private List<String> instructions;
    private List<String> muscleGroups;
    private List<String> equipment;
    private String difficulty;
    private String category;
    private String imageUrl;
    private String videoUrl;
    private List<String> tips;
    private List<String> variations;
    private Instant createdAt;
    private Instant updatedAt;
}