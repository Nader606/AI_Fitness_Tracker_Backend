package com.nader.fit.fitapp.dto;

import com.nader.fit.fitapp.domain.Exercise.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExerciseFilterRequest {
    private String query;
    private List<String> muscleGroups;
    private List<String> equipment;
    private String difficulty;
    private String category;
}