package com.nader.fit.fitapp.dto;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
public class WorkoutSummaryDTO {
    private UUID id;
    private String title;
    private Instant startedAt;
    private Instant endedAt;
    private int exerciseCount;
    private int setCount;
}