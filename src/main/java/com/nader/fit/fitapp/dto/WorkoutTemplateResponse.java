package com.nader.fit.fitapp.dto;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class WorkoutTemplateResponse {
    private UUID id;
    private String name;
    private String description;
    private List<TemplateExerciseDTO> exercises;
}


