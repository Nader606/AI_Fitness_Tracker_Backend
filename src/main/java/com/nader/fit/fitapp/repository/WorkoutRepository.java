package com.nader.fit.fitapp.repository;

import com.nader.fit.fitapp.domain.Workout;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface WorkoutRepository extends JpaRepository<Workout, UUID> {
    Page<Workout> findByUserIdAndStartedAtBetween(String userId, Instant from, Instant to, Pageable pageable);
    Page<Workout> findByUserId(String userId, Pageable pageable);
    Optional<Workout> findByIdAndUserId(UUID id, String userId);
}