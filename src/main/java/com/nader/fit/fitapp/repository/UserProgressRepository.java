package com.nader.fit.fitapp.repository;

import com.nader.fit.fitapp.domain.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface UserProgressRepository extends JpaRepository<UserProgress, UUID> {
    List<UserProgress> findTop10ByUserIdOrderByRecordedAtDesc(String userId);
    List<UserProgress> findByUserIdAndExerciseIdAndRecordedAtBetween(String userId, String exerciseId, Instant from, Instant to);
}