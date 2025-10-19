package com.nader.fit.fitapp.service;

import com.nader.fit.fitapp.domain.Exercise;
import com.nader.fit.fitapp.dto.ExerciseResponse;
import com.nader.fit.fitapp.repository.ExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;

    public List<ExerciseResponse> getAllExercises() {
        return exerciseRepository.findByDeletedAtIsNull()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public ExerciseResponse getExerciseById(String id) {
        Exercise exercise = exerciseRepository.findById(id)
                .filter(e -> e.getDeletedAt() == null)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
        return toResponse(exercise);
    }

    public List<ExerciseResponse> searchExercises(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllExercises();
        }

        return exerciseRepository.searchByNameOrDescription(query.trim())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ExerciseResponse> filterExercises(
            String query,
            List<String> muscleGroups,
            List<String>  equipment,
            List<String> difficulty,
            String category) {

        // If there's a query, prioritize text search
        if (query != null && !query.trim().isEmpty()) {
            return searchExercises(query);
        }

        List<Exercise> allExercises = exerciseRepository.findByDeletedAtIsNull();

        return allExercises.stream()
                .filter(exercise -> {
                    // Filter by muscle groups
                    if (muscleGroups != null && !muscleGroups.isEmpty()) {
                        boolean hasMatchingMuscleGroup = muscleGroups.stream()
                                .anyMatch(mg -> exercise.getMuscleGroups() != null &&
                                        exercise.getMuscleGroups().contains(mg));
                        if (!hasMatchingMuscleGroup) return false;
                    }

                    // Filter by equipment
                    if (equipment != null && !equipment.isEmpty()) {
                        boolean hasMatchingEquipment = equipment.stream() // Error: equipment is a String
                                .anyMatch(eq -> exercise.getEquipment() != null &&
                                        exercise.getEquipment().contains(eq));
                        if (!hasMatchingEquipment) return false;
                    }

                    // Filter by difficulty
                    if (difficulty != null && !difficulty.isEmpty()) {
                        boolean hasMatchingDifficulty = difficulty.stream()
                                .anyMatch(d -> exercise.getDifficulty() != null &&
                                        exercise.getDifficulty().equals(d));
                        if (!hasMatchingDifficulty) return false;
                    }

                    // Filter by category
                    if (category != null && !category.trim().isEmpty()) {
                        return exercise.getCategory() != null &&
                                exercise.getCategory().equalsIgnoreCase(category.trim());
                    }

                    return true;
                })
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public List<ExerciseResponse> getExercisesByMuscleGroup(String muscleGroup) {
        return exerciseRepository.findByDeletedAtIsNull()
                .stream()
                .filter(exercise -> exercise.getMuscleGroups() != null &&
                        exercise.getMuscleGroups().contains(muscleGroup))
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ExerciseResponse toResponse(Exercise exercise) {
        return ExerciseResponse.builder()
                .id(exercise.getId())
                .name(exercise.getName())
                .description(exercise.getDescription())
                .instructions(exercise.getInstructions())
                .muscleGroups(exercise.getMuscleGroups())
                .equipment(exercise.getEquipment())
                .difficulty(exercise.getDifficulty())
                .category(exercise.getCategory())
                .imageUrl(exercise.getImageUrl())
                .videoUrl(exercise.getVideoUrl())
                .tips(exercise.getTips())
                .variations(exercise.getVariations())
                .createdAt(exercise.getCreatedAt())
                .updatedAt(exercise.getUpdatedAt())
                .build();
    }

    @GetMapping("/exercises/count")
    public ResponseEntity<Long> getExerciseCount() {
        return ResponseEntity.ok(exerciseRepository.count());
    }

}