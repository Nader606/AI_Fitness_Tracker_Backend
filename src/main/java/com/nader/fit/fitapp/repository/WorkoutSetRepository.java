package com.nader.fit.fitapp.repository;

import com.nader.fit.fitapp.domain.WorkoutSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutSetRepository extends JpaRepository<WorkoutSet, UUID> {
    List<WorkoutSet> findByWorkoutExercise_Id(UUID workoutExerciseId);
    Optional<WorkoutSet> findByIdAndWorkoutExercise_Workout_UserId(UUID id, String userId);
}