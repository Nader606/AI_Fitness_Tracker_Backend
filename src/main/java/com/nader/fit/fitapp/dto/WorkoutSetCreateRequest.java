package com.nader.fit.fitapp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WorkoutSetCreateRequest {
    @Min(1)
    private int setNumber;

    @Min(1)
    private int reps;

    @NotNull
    private BigDecimal weightKg;

    @Min(0)
    private Integer restSeconds;

    private BigDecimal rpe;
}