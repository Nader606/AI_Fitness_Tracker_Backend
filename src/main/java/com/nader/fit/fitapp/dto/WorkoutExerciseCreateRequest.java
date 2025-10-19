package com.nader.fit.fitapp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WorkoutExerciseCreateRequest {
    @NotBlank
    @Size(max = 191)
    private String exerciseId;

    @NotBlank
    @Size(max = 200)
    private String exerciseName;

    @Min(0)
    private int orderIndex;

    @Size(max = 1000)
    private String notes;
}