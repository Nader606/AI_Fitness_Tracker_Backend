package com.nader.fit.fitapp.controller;


import com.nader.fit.fitapp.dto.ExerciseResponse;
import com.nader.fit.fitapp.service.ExerciseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {
        "http://localhost:8081",
        "exp://192.168.178.102:8081",
        "http://192.168.178.102:8081"  // Add this
})
@RequiredArgsConstructor
@Tag(name = "Exercises")
public class ExerciseController {

    @Autowired
    private ExerciseService exerciseService;


    @GetMapping("/exercises")
    @Operation(summary = "Get all exercises")
    @Cacheable("exercises")
    public ResponseEntity<List<ExerciseResponse>> getAllExercises(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(exerciseService.getAllExercises());
    }

    @GetMapping("/exercises/{id}")
    @Operation(summary = "Get exercise by ID")
    public ResponseEntity<ExerciseResponse> getExerciseById(@PathVariable String id) {
        return ResponseEntity.ok(exerciseService.getExerciseById(id));
    }

    @GetMapping("/exercises/search")
    @Operation(summary = "Search and filter exercises")
    public ResponseEntity<List<ExerciseResponse>> searchExercises(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> muscleGroups,
            @RequestParam(required = false) List<String>  equipment,
            @RequestParam(required = false) List<String> difficulty,
            @RequestParam(required = false) String category) {



        return ResponseEntity.ok(exerciseService.filterExercises(query,muscleGroups,equipment,difficulty,category));
    }

    @GetMapping("/exercises/muscle-group/{muscleGroup}")
    @Operation(summary = "Get exercises by muscle group")
    public ResponseEntity<List<ExerciseResponse>> getExercisesByMuscleGroup(
            @PathVariable String muscleGroup) {
        return ResponseEntity.ok(exerciseService.getExercisesByMuscleGroup(muscleGroup));
    }

    @GetMapping("/exercises/count")
    public ResponseEntity<Long> getExerciseCount() {
        return ResponseEntity.ok(exerciseService.getExerciseCount().getBody());
    }

}