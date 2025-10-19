package com.nader.fit.fitapp.controller;

import com.nader.fit.fitapp.dto.WorkoutResponse;
import com.nader.fit.fitapp.dto.WorkoutTemplateCreateRequest;
import com.nader.fit.fitapp.dto.WorkoutTemplateResponse;
import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.service.TemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
@Tag(name = "Templates")
public class TemplateController {

    private final TemplateService templateService;

    @GetMapping
    @Operation(summary = "Get user's workout templates")
    public ResponseEntity<List<WorkoutTemplateResponse>> list(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(templateService.listTemplates(principal));
    }

    @PostMapping
    @Operation(summary = "Create workout template")
    public ResponseEntity<WorkoutTemplateResponse> create(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                          @Valid @RequestBody WorkoutTemplateCreateRequest request) {
        return ResponseEntity.ok(templateService.createTemplate(principal, request));
    }

    @PostMapping("/{id}/start")
    @Operation(summary = "Start workout from template")
    public ResponseEntity<WorkoutResponse> start(@AuthenticationPrincipal CustomUserPrincipal principal,
                                                 @PathVariable("id") UUID templateId) {
        return ResponseEntity.ok(templateService.startFromTemplate(principal, templateId));
    }
}


