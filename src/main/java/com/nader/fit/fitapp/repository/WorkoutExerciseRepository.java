package com.nader.fit.fitapp.repository;

import com.nader.fit.fitapp.domain.WorkoutExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutExerciseRepository extends JpaRepository<WorkoutExercise, UUID> {
    Optional<WorkoutExercise> findByIdAndWorkout_UserId(UUID id, String userId);
    List<WorkoutExercise> findByWorkout_IdAndWorkout_UserId(UUID workoutId, String userId);
    Optional<WorkoutExercise> findByIdAndWorkout_IdAndWorkout_UserId(UUID id, UUID workoutId, String userId);
}