package com.nader.fit.fitapp.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class WorkoutSetResponse {
    private UUID id;
    private int setNumber;
    private int reps;
    private BigDecimal weightKg;
    private Integer restSeconds;
    private BigDecimal rpe;
}