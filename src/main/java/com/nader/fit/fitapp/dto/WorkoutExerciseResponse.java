package com.nader.fit.fitapp.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class WorkoutExerciseResponse {
    private UUID id;
    private String exerciseId;
    private String exerciseName;
    private int orderIndex;
    private String notes;
    private List<WorkoutSetResponse> sets;
}