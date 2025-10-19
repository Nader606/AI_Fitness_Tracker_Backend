package com.nader.fit.fitapp.service;

import com.nader.fit.fitapp.domain.Workout;
import com.nader.fit.fitapp.domain.WorkoutExercise;
import com.nader.fit.fitapp.domain.WorkoutSet;
import com.nader.fit.fitapp.dto.*;
import com.nader.fit.fitapp.exception.NotFoundException;
import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.repository.WorkoutExerciseRepository;
import com.nader.fit.fitapp.repository.WorkoutRepository;
import com.nader.fit.fitapp.repository.WorkoutSetRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutExerciseRepository workoutExerciseRepository;
    private final WorkoutSetRepository workoutSetRepository;

    @Transactional
    public WorkoutResponse createWorkout(CustomUserPrincipal principal, WorkoutCreateRequest request) {
        Workout workout = Workout.builder()
                .userId(principal.getUserId())
                .title(request.getTitle())
                .notes(request.getNotes())
                .startedAt(request.getStartedAt() != null ? request.getStartedAt() : Instant.now())
                .endedAt(request.getEndedAt())
                .templateId(request.getTemplateId())
                .build();
        Workout saved = workoutRepository.save(workout);
        return toWorkoutResponse(saved, List.of());
    }

    public Page<WorkoutResponse> listWorkouts(CustomUserPrincipal principal, int page, int size, String sortBy, String direction) {
        Sort sort = Sort.by("startedAt");
        if (sortBy != null && !sortBy.isBlank()) {
            sort = Sort.by(sortBy);
        }
        if ("desc".equalsIgnoreCase(direction)) sort = sort.descending(); else sort = sort.ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return workoutRepository.findByUserId(principal.getUserId(), pageable)
                .map(w -> toWorkoutResponse(w, workoutExerciseRepository.findByWorkout_IdAndWorkout_UserId(w.getId(), principal.getUserId())
                        .stream().map(this::toExerciseResponse).collect(Collectors.toList())));
    }

    public WorkoutResponse getWorkout(CustomUserPrincipal principal, UUID id) {
        Workout workout = workoutRepository.findByIdAndUserId(id, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Workout not found"));
        List<WorkoutExerciseResponse> exercises = workoutExerciseRepository
                .findByWorkout_IdAndWorkout_UserId(id, principal.getUserId())
                .stream().map(this::toExerciseResponse).collect(Collectors.toList());
        return toWorkoutResponse(workout, exercises);
    }

    @Transactional
    public WorkoutResponse updateWorkout(CustomUserPrincipal principal, UUID id, WorkoutUpdateRequest request) {
        Workout workout = workoutRepository.findByIdAndUserId(id, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Workout not found"));
        if (request.getTitle() != null) workout.setTitle(request.getTitle());
        if (request.getNotes() != null) workout.setNotes(request.getNotes());
        if (request.getStartedAt() != null) workout.setStartedAt(request.getStartedAt());
        if (request.getEndedAt() != null) workout.setEndedAt(request.getEndedAt());
        Workout saved = workoutRepository.save(workout);
        List<WorkoutExerciseResponse> exercises = workoutExerciseRepository
                .findByWorkout_IdAndWorkout_UserId(id, principal.getUserId())
                .stream().map(this::toExerciseResponse).collect(Collectors.toList());
        return toWorkoutResponse(saved, exercises);
    }

    @Transactional
    public void deleteWorkout(CustomUserPrincipal principal, UUID id) {
        Workout workout = workoutRepository.findByIdAndUserId(id, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Workout not found"));
        workoutRepository.delete(workout);
    }

    @Transactional
    public WorkoutExerciseResponse addExercise(CustomUserPrincipal principal, UUID workoutId, WorkoutExerciseCreateRequest request) {
        Workout workout = workoutRepository.findByIdAndUserId(workoutId, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Workout not found"));
        WorkoutExercise ex = WorkoutExercise.builder()
                .workout(workout)
                .exerciseId(request.getExerciseId())
                .exerciseName(request.getExerciseName())
                .orderIndex(request.getOrderIndex())
                .notes(request.getNotes())
                .build();
        WorkoutExercise saved = workoutExerciseRepository.save(ex);
        return toExerciseResponse(saved);
    }

    @Transactional
    public WorkoutExerciseResponse updateExercise(CustomUserPrincipal principal, UUID workoutId, UUID exerciseId, WorkoutExerciseUpdateRequest request) {
        WorkoutExercise ex = workoutExerciseRepository.findByIdAndWorkout_IdAndWorkout_UserId(exerciseId, workoutId, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        if (request.getExerciseName() != null) ex.setExerciseName(request.getExerciseName());
        if (request.getOrderIndex() != null) ex.setOrderIndex(request.getOrderIndex());
        if (request.getNotes() != null) ex.setNotes(request.getNotes());
        return toExerciseResponse(workoutExerciseRepository.save(ex));
    }

    @Transactional
    public void deleteExercise(CustomUserPrincipal principal, UUID workoutId, UUID exerciseId) {
        WorkoutExercise ex = workoutExerciseRepository.findByIdAndWorkout_IdAndWorkout_UserId(exerciseId, workoutId, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        workoutExerciseRepository.delete(ex);
    }

    @Transactional
    public WorkoutSetResponse addSet(CustomUserPrincipal principal, UUID workoutId, UUID exerciseId, WorkoutSetCreateRequest request) {
        WorkoutExercise ex = workoutExerciseRepository.findByIdAndWorkout_IdAndWorkout_UserId(exerciseId, workoutId, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Exercise not found"));
        WorkoutSet set = WorkoutSet.builder()
                .workoutExercise(ex)
                .setNumber(request.getSetNumber())
                .reps(request.getReps())
                .weightKg(request.getWeightKg())
                .restSeconds(request.getRestSeconds())
                .rpe(request.getRpe())
                .build();
        return toSetResponse(workoutSetRepository.save(set));
    }

    @Transactional
    public WorkoutSetResponse updateSet(CustomUserPrincipal principal, UUID setId, WorkoutSetUpdateRequest request) {
        WorkoutSet set = workoutSetRepository.findById(setId)
                .filter(s -> workoutSetRepository.findByIdAndWorkoutExercise_Workout_UserId(setId, principal.getUserId()).isPresent())
                .orElseThrow(() -> new NotFoundException("Set not found"));
        if (request.getSetNumber() != null) set.setSetNumber(request.getSetNumber());
        if (request.getReps() != null) set.setReps(request.getReps());
        if (request.getWeightKg() != null) set.setWeightKg(request.getWeightKg());
        if (request.getRestSeconds() != null) set.setRestSeconds(request.getRestSeconds());
        if (request.getRpe() != null) set.setRpe(request.getRpe());
        return toSetResponse(workoutSetRepository.save(set));
    }

    @Transactional
    public void deleteSet(CustomUserPrincipal principal, UUID setId) {
        WorkoutSet set = workoutSetRepository.findByIdAndWorkoutExercise_Workout_UserId(setId, principal.getUserId())
                .orElseThrow(() -> new NotFoundException("Set not found"));
        workoutSetRepository.delete(set);
    }

    private WorkoutResponse toWorkoutResponse(Workout workout, List<WorkoutExerciseResponse> exercises) {
        return WorkoutResponse.builder()
                .id(workout.getId())
                .title(workout.getTitle())
                .notes(workout.getNotes())
                .startedAt(workout.getStartedAt())
                .endedAt(workout.getEndedAt())
                .templateId(workout.getTemplateId())
                .exercises(exercises)
                .build();
    }

    private WorkoutExerciseResponse toExerciseResponse(WorkoutExercise ex) {
        List<WorkoutSetResponse> sets = workoutSetRepository.findByWorkoutExercise_Id(ex.getId())
                .stream().map(this::toSetResponse).collect(Collectors.toList());
        return WorkoutExerciseResponse.builder()
                .id(ex.getId())
                .exerciseId(ex.getExerciseId())
                .exerciseName(ex.getExerciseName())
                .orderIndex(ex.getOrderIndex())
                .notes(ex.getNotes())
                .sets(sets)
                .build();
    }

    private WorkoutSetResponse toSetResponse(WorkoutSet set) {
        return WorkoutSetResponse.builder()
                .id(set.getId())
                .setNumber(set.getSetNumber())
                .reps(set.getReps())
                .weightKg(set.getWeightKg())
                .restSeconds(set.getRestSeconds())
                .rpe(set.getRpe())
                .build();
    }
}


