package com.nader.fit.fitapp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WorkoutExerciseUpdateRequest {
    @Size(max = 200)
    private String exerciseName;

    @Min(0)
    private Integer orderIndex;

    @Size(max = 1000)
    private String notes;
}