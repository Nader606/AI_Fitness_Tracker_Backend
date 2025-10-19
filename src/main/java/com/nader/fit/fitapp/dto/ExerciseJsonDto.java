package com.nader.fit.fitapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO that matches the JSON structure from the exercise database
 */
@Data
public class ExerciseJsonDto {

    private String name;
    private String force;

    @JsonProperty("level")
    private String difficulty;

    private String mechanic;
    private List<String> equipment;

    @JsonProperty("primaryMuscles")
    private List<String> primaryMuscles;

    @JsonProperty("secondaryMuscles")
    private List<String> secondaryMuscles;

    private List<String> instructions;
    private String category;
    private List<String> images;
    private String id;

    @JsonProperty("imageUrls")
    private List<String> imageUrls;

    /**
     * Combines primary and secondary muscles into a single list
     */
    public List<String> getMuscleGroups() {
        List<String> combined = new ArrayList<>();
        if (primaryMuscles != null) {
            combined.addAll(primaryMuscles);
        }
        if (secondaryMuscles != null) {
            combined.addAll(secondaryMuscles);
        }
        return combined;
    }

    /**
     * Gets the first image URL if available
     */
    public String getImageUrl() {
        if (imageUrls != null && !imageUrls.isEmpty()) {
            return imageUrls.get(0);
        }
        return null;
    }
}