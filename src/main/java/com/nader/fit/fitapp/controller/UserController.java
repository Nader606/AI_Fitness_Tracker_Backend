package com.nader.fit.fitapp.controller;

import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Return current authenticated user info
    @GetMapping("/me")
    public ResponseEntity<?> me(@AuthenticationPrincipal CustomUserPrincipal principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of("error", "unauthenticated"));
        }
        Map<String, Object> body = new HashMap<>();
        body.put("userId", principal.getUserId());
        body.put("email", principal.getEmail());
        body.put("fullName", principal.getFullName()); // null is OK here; Jackson will render it as null
        body.put("roles", principal.getRoles() != null ? principal.getRoles() : Collections.emptySet());
        return ResponseEntity.ok(body);
    }

    // Simple protected endpoint
    @GetMapping("/protected/hello")
    public ResponseEntity<?> hello(@AuthenticationPrincipal CustomUserPrincipal principal) {
        return ResponseEntity.ok(Map.of(
                "message", "Hello, " + (principal.getFullName() == null || principal.getFullName().isEmpty()
                        ? principal.getEmail() : principal.getFullName())
        ));
    }

    // Role-based access example
    @GetMapping("/admin/metrics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> metrics() {
        return ResponseEntity.ok(Map.of(
                "uptime", userService.getUptimeSeconds(),
                "status", "ok"
        ));
    }
}