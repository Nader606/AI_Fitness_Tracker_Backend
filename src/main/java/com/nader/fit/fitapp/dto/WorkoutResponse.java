package com.nader.fit.fitapp.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class WorkoutResponse {
    private UUID id;
    private String title;
    private String notes;
    private Instant startedAt;
    private Instant endedAt;
    private UUID templateId;
    private List<WorkoutExerciseResponse> exercises;
}