package com.nader.fit.fitapp.dto;

import com.nader.fit.fitapp.validation.StartBeforeEnd;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
@StartBeforeEnd(startField = "startedAt", endField = "endedAt", message = "endedAt must be after startedAt")
public class WorkoutCreateRequest {
    @NotBlank
    @Size(max = 200)
    private String title;

    @Size(max = 2000)
    private String notes;

    private Instant startedAt;
    private Instant endedAt;

    private UUID templateId; // optional source template
}