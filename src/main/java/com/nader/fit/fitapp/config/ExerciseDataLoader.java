package com.nader.fit.fitapp.config;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nader.fit.fitapp.domain.Exercise;
import com.nader.fit.fitapp.dto.ExerciseJsonDto;
import com.nader.fit.fitapp.repository.ExerciseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ExerciseDataLoader implements CommandLineRunner {

    private final ExerciseRepository exerciseRepository;
    private final ObjectMapper objectMapper;

    public ExerciseDataLoader(ExerciseRepository exerciseRepository, ObjectMapper objectMapper) {
        this.exerciseRepository = exerciseRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) throws Exception {
        try (InputStream inputStream = new ClassPathResource("data/all_exercises.json").getInputStream()) {
            // Read as DTO that matches the JSON structure
            List<ExerciseJsonDto> exerciseDtos = objectMapper.readValue(
                    inputStream, new TypeReference<List<ExerciseJsonDto>>() {}
            );

            System.out.println("📥 Total JSON objects: " + exerciseDtos.size());

            // Convert DTOs to Exercise entities
            List<Exercise> exercises = exerciseDtos.stream()
                    .map(this::convertToEntity)
                    .toList();

            // Get existing exercise names to avoid duplicates
            List<String> existingNames = exerciseRepository.findAll()
                    .stream()
                    .map(Exercise::getName)
                    .toList();

            // Filter out existing exercises
            List<Exercise> newExercises = exercises.stream()
                    .filter(ex -> !existingNames.contains(ex.getName()))
                    .toList();

            System.out.println("🔹 New exercises to load: " + newExercises.size());

            if (!newExercises.isEmpty()) {
                exerciseRepository.saveAll(newExercises);
                System.out.println("✅ Loaded " + newExercises.size() + " new exercises.");
            } else {
                System.out.println("ℹ️ No new exercises to load.");
            }
        } catch (Exception e) {
            System.err.println("❌ Failed to load exercises: " + e.getMessage());
            e.printStackTrace();
        }
    }
    /**
     * Converts ExerciseJsonDto to Exercise entity
     */
    private Exercise convertToEntity(ExerciseJsonDto dto) {
        return Exercise.builder()
                .name(dto.getName())
                .description(dto.getForce()) // Using force as description since there's no description in JSON
                .instructions(dto.getInstructions())
                .muscleGroups(dto.getMuscleGroups()) // This combines primary and secondary muscles
                .equipment(dto.getEquipment())
                .difficulty(normalizeDifficulty(dto.getDifficulty()))
                .category(dto.getCategory())
                .imageUrl(dto.getImageUrl())
                .build();
    }

    /**
     * Normalizes difficulty to match your database values
     */
    private String normalizeDifficulty(String level) {
        if (level == null) return "beginner";

        return switch (level.toLowerCase()) {
            case "beginner" -> "Beginner";
            case "intermediate" -> "Intermediate";
            case "advanced", "expert" -> "Advanced";
            default -> "Beginner";
        };
    }

}