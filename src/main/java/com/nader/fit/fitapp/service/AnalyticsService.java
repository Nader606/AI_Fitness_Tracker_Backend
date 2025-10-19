package com.nader.fit.fitapp.service;

import com.nader.fit.fitapp.domain.UserProgress;
import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.repository.UserProgressRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final UserProgressRepository userProgressRepository;

    public Map<String, Object> getProgress(CustomUserPrincipal principal) {
        Map<String, Object> out = new HashMap<>();
        List<UserProgress> latest = userProgressRepository.findTop10ByUserIdOrderByRecordedAtDesc(principal.getUserId());
        out.put("latest", latest);
        return out;
    }

    public Map<String, Object> getStatistics(CustomUserPrincipal principal) {
        Map<String, Object> out = new HashMap<>();
        Instant now = Instant.now();
        Instant weekAgo = now.minus(7, ChronoUnit.DAYS);
        List<UserProgress> lastWeek = userProgressRepository.findByUserIdAndExerciseIdAndRecordedAtBetween(principal.getUserId(), "*", weekAgo, now);
        // Placeholder aggregate since exerciseId filter is simplistic; frontend can request per exercise later
        BigDecimal max1rm = lastWeek.stream()
                .map(UserProgress::getOneRmEstimate)
                .filter(v -> v != null)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        out.put("maxOneRmLastWeek", max1rm);
        return out;
    }
}


