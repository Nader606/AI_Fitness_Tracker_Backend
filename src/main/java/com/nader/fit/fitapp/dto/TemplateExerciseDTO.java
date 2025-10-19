package com.nader.fit.fitapp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class TemplateExerciseDTO {
    @NotBlank
    private String exerciseId;
    @NotBlank
    private String exerciseName;
    private int orderIndex;
    @Size(max = 1000)
    private String notes;
    @Valid
    private List<TemplateSetDTO> sets;
}


