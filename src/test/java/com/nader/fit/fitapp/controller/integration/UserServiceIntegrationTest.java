package com.nader.fit.fitapp.controller.integration;


import com.nader.fit.fitapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Test
    void contextLoads() {
        assertNotNull(userService);
    }

    @Test
    void getUptimeSeconds_integrationTest() {
        // When
        long uptime = userService.getUptimeSeconds();

        // Then
        assertTrue(uptime >= 0);
        assertNotNull(uptime);
    }
}
