package com.nader.fit.fitapp.dto;

import com.nader.fit.fitapp.validation.StartBeforeEnd;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
@StartBeforeEnd(startField = "startedAt", endField = "endedAt", message = "endedAt must be after startedAt")
public class WorkoutUpdateRequest {
    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String notes;

    private Instant startedAt;
    private Instant endedAt;
}