package com.nader.fit.fitapp.controller.integration;

import com.nader.fit.fitapp.security.WithMockCustomUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockCustomUser(roles = {"ADMIN"})
    void adminMetrics_fullIntegration() throws Exception {
        mockMvc.perform(get("/api/admin/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uptime").exists())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.uptime").value(org.hamcrest.Matchers.greaterThanOrEqualTo(0)));
    }

    @Test
    @WithMockCustomUser(email = "test@example.com", fullName = "Test User")
    void protectedHello_fullIntegration() throws Exception {
        mockMvc.perform(get("/api/protected/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, Test User"));
    }
}