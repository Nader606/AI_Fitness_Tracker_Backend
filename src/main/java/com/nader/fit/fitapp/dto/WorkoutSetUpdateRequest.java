package com.nader.fit.fitapp.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkoutSetUpdateRequest {
    @Min(1)
    private Integer setNumber;

    @Min(1)
    private Integer reps;

    private BigDecimal weightKg;

    @Min(0)
    private Integer restSeconds;

    private BigDecimal rpe;
}