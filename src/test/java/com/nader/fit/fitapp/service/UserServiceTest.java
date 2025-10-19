package com.nader.fit.fitapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void getUptimeSeconds_shouldReturnNonNegativeValue() {
        // When
        long uptime = userService.getUptimeSeconds();

        // Then
        assertTrue(uptime >= 0, "Uptime should be non-negative");
    }

    @Test
    void getUptimeSeconds_shouldReturnMonotonicValue() throws InterruptedException {
        // Given
        long firstCall = userService.getUptimeSeconds();

        // When
        Thread.sleep(100); // Small delay
        long secondCall = userService.getUptimeSeconds();

        // Then
        assertTrue(secondCall >= firstCall, "Uptime should be monotonic non-decreasing");
    }

    @Test
    void getUptimeSeconds_shouldReturnReasonableValue() {
        // When
        long uptime = userService.getUptimeSeconds();

        // Then
        assertTrue(uptime > 0, "Uptime should be positive after JVM startup");
        assertTrue(uptime < 86400, "Uptime should be less than 24 hours for typical test runs");
    }
}