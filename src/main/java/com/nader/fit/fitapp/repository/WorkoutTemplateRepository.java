package com.nader.fit.fitapp.repository;

import com.nader.fit.fitapp.domain.WorkoutTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutTemplateRepository extends JpaRepository<WorkoutTemplate, UUID> {
    List<WorkoutTemplate> findByUserIdOrderByCreatedAtDesc(String userId);
    Optional<WorkoutTemplate> findByIdAndUserId(UUID id, String userId);
}