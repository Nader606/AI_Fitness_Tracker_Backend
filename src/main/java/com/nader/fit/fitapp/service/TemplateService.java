package com.nader.fit.fitapp.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nader.fit.fitapp.domain.Workout;
import com.nader.fit.fitapp.domain.WorkoutExercise;
import com.nader.fit.fitapp.domain.WorkoutSet;
import com.nader.fit.fitapp.domain.WorkoutTemplate;
import com.nader.fit.fitapp.dto.*;
import com.nader.fit.fitapp.exception.NotFoundException;
import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.repository.WorkoutRepository;
import com.nader.fit.fitapp.repository.WorkoutTemplateRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TemplateService {

    private final WorkoutTemplateRepository workoutTemplateRepository;
    private final WorkoutRepository workoutRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<WorkoutTemplateResponse> listTemplates(CustomUserPrincipal principal) {
        return workoutTemplateRepository.findByUserIdOrderByCreatedAtDesc(principal.getUserId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public WorkoutTemplateResponse createTemplate(CustomUserPrincipal principal, WorkoutTemplateCreateRequest request) {
        try {
            String json = objectMapper.writeValueAsString(request.getExercises());
            WorkoutTemplate entity = WorkoutTemplate.builder()
                    .userId(principal.getUserId())
                    .name(request.getName())
                    .description(request.getDescription())
                    .exercisesJson(json)
                    .build();
            return toResponse(workoutTemplateRepository.save(entity));
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize template exercises", e);
        }
    }

    @Transactional
    public WorkoutResponse startFromTemplate(CustomUserPrincipal principal, UUID templateId) {
        WorkoutTemplate template = workoutTemplateRepository.findById(templateId)
                .filter(t -> t.getUserId().equals(principal.getUserId()))
                .orElseThrow(() -> new NotFoundException("Template not found"));
        Workout workout = Workout.builder()
                .userId(principal.getUserId())
                .title(template.getName())
                .notes(template.getDescription())
                .startedAt(Instant.now())
                .templateId(template.getId())
                .build();
        Workout savedWorkout = workoutRepository.save(workout);
        // expand exercises (sets are optional from template)
        try {
            List<TemplateExerciseDTO> exercises = objectMapper.readValue(template.getExercisesJson(), new TypeReference<>(){});
            for (TemplateExerciseDTO e : exercises) {
                WorkoutExercise we = WorkoutExercise.builder()
                        .workout(savedWorkout)
                        .exerciseId(e.getExerciseId())
                        .exerciseName(e.getExerciseName())
                        .orderIndex(e.getOrderIndex())
                        .notes(e.getNotes())
                        .build();
                savedWorkout.getExercises().add(we);
                if (e.getSets() != null) {
                    for (TemplateSetDTO s : e.getSets()) {
                        WorkoutSet ws = WorkoutSet.builder()
                                .workoutExercise(we)
                                .setNumber(s.getSetNumber())
                                .reps(s.getReps())
                                .weightKg(s.getWeightKg())
                                .restSeconds(s.getRestSeconds())
                                .rpe(s.getRpe())
                                .build();
                        we.getSets().add(ws);
                    }
                }
            }
            Workout persisted = workoutRepository.save(savedWorkout);
            return WorkoutResponse.builder()
                    .id(persisted.getId())
                    .title(persisted.getTitle())
                    .notes(persisted.getNotes())
                    .startedAt(persisted.getStartedAt())
                    .endedAt(persisted.getEndedAt())
                    .templateId(persisted.getTemplateId())
                    .exercises(List.of())
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize template exercises", e);
        }
    }

    private WorkoutTemplateResponse toResponse(WorkoutTemplate template) {
        try {
            List<TemplateExerciseDTO> ex = objectMapper.readValue(template.getExercisesJson(), new TypeReference<>(){});
            WorkoutTemplateResponse resp = new WorkoutTemplateResponse();
            resp.setId(template.getId());
            resp.setName(template.getName());
            resp.setDescription(template.getDescription());
            resp.setExercises(ex);
            return resp;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse exercises JSON", e);
        }
    }
}


