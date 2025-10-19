package com.nader.fit.fitapp.controller;

import com.nader.fit.fitapp.dto.*;
import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.service.WorkoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Workouts")
public class WorkoutController {

    private final WorkoutService workoutService;

    @PostMapping("/workouts")
    @Operation(summary = "Create new workout session")
    public ResponseEntity<WorkoutResponse> createWorkout(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                         @Valid @RequestBody WorkoutCreateRequest request) {
        return ResponseEntity.ok(workoutService.createWorkout(principal, request));
    }

    @GetMapping("/workouts")
    @Operation(summary = "Get user's workout history")
    public ResponseEntity<Page<WorkoutResponse>> listWorkouts(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                              @RequestParam(defaultValue = "0") int page,
                                                              @RequestParam(defaultValue = "20") int size,
                                                              @RequestParam(required = false) String sortBy,
                                                              @RequestParam(defaultValue = "desc") String direction) {
        return ResponseEntity.ok(workoutService.listWorkouts(principal, page, size, sortBy, direction));
    }

    @GetMapping("/workouts/{id}")
    @Operation(summary = "Get specific workout details")
    public ResponseEntity<WorkoutResponse> getWorkout(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                      @PathVariable UUID id) {
        return ResponseEntity.ok(workoutService.getWorkout(principal, id));
    }

    @PutMapping("/workouts/{id}")
    @Operation(summary = "Update workout")
    public ResponseEntity<WorkoutResponse> updateWorkout(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                         @PathVariable UUID id,
                                                         @Valid @RequestBody WorkoutUpdateRequest request) {
        return ResponseEntity.ok(workoutService.updateWorkout(principal, id, request));
    }

    @DeleteMapping("/workouts/{id}")
    @Operation(summary = "Delete workout")
    public ResponseEntity<Void> deleteWorkout(@AuthenticationPrincipal CustomUserPrincipal principal,
                                              @PathVariable UUID id) {
        workoutService.deleteWorkout(principal, id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/workouts/{id}/exercises")
    @Operation(summary = "Add exercise to workout")
    public ResponseEntity<WorkoutExerciseResponse> addExercise(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                               @PathVariable("id") UUID workoutId,
                                                               @Valid @RequestBody WorkoutExerciseCreateRequest request) {
        return ResponseEntity.ok(workoutService.addExercise(principal, workoutId, request));
    }

    @PutMapping("/workouts/{workoutId}/exercises/{exerciseId}")
    @Operation(summary = "Update exercise in workout")
    public ResponseEntity<WorkoutExerciseResponse> updateExercise(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                                  @PathVariable UUID workoutId,
                                                                  @PathVariable UUID exerciseId,
                                                                  @Valid @RequestBody WorkoutExerciseUpdateRequest request) {
        return ResponseEntity.ok(workoutService.updateExercise(principal, workoutId, exerciseId, request));
    }

    @DeleteMapping("/workouts/{workoutId}/exercises/{exerciseId}")
    @Operation(summary = "Remove exercise from workout")
    public ResponseEntity<Void> deleteExercise(@AuthenticationPrincipal CustomUserPrincipal principal,
                                               @PathVariable UUID workoutId,
                                               @PathVariable UUID exerciseId) {
        workoutService.deleteExercise(principal, workoutId, exerciseId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/workouts/{workoutId}/exercises/{exerciseId}/sets")
    @Operation(summary = "Add set to exercise")
    public ResponseEntity<WorkoutSetResponse> addSet(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                     @PathVariable UUID workoutId,
                                                     @PathVariable UUID exerciseId,
                                                     @Valid @RequestBody WorkoutSetCreateRequest request) {
        return ResponseEntity.ok(workoutService.addSet(principal, workoutId, exerciseId, request));
    }

    @PutMapping("/sets/{setId}")
    @Operation(summary = "Update set details")
    public ResponseEntity<WorkoutSetResponse> updateSet(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                        @PathVariable UUID setId,
                                                        @Valid @RequestBody WorkoutSetUpdateRequest request) {
        return ResponseEntity.ok(workoutService.updateSet(principal, setId, request));
    }

    @DeleteMapping("/sets/{setId}")
    @Operation(summary = "Delete set")
    public ResponseEntity<Void> deleteSet(@AuthenticationPrincipal CustomUserPrincipal principal,
                                          @PathVariable UUID setId) {
        workoutService.deleteSet(principal, setId);
        return ResponseEntity.noContent().build();
    }
}


