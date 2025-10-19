package com.nader.fit.fitapp.controller;

import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.service.AnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/progress")
    @Operation(summary = "Get user progress analytics")
    public ResponseEntity<Map<String, Object>> getProgress(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(analyticsService.getProgress(principal));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get workout statistics")
    public ResponseEntity<Map<String, Object>> getStatistics(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(analyticsService.getStatistics(principal));
    }
}


