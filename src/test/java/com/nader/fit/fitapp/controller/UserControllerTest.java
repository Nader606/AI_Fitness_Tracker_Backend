package com.nader.fit.fitapp.controller;

import com.nader.fit.fitapp.security.WithMockCustomUser;
import com.nader.fit.fitapp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void me_shouldReturnUnauthenticatedForNoAuth() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockCustomUser(email = "test@example.com", fullName = "Test User")
    void me_shouldReturnUserInfo() throws Exception {
        mockMvc.perform(get("/api/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value("test-user-id"))
                .andExpect(jsonPath("$.email").value("test@example.com"))
                .andExpect(jsonPath("$.fullName").value("Test User"));
    }

    @Test
    @WithMockCustomUser(email = "test@example.com", fullName = "Test User")
    void protectedHello_shouldReturnGreeting() throws Exception {
        mockMvc.perform(get("/api/protected/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello, Test User"));
    }

    @Test
    @WithMockCustomUser(email = "test@example.com", roles = {"ADMIN"})
    void adminMetrics_shouldReturnMetricsWithUptime() throws Exception {
        // Given
        when(userService.getUptimeSeconds()).thenReturn(300L);

        // When & Then
        mockMvc.perform(get("/api/admin/metrics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uptime").value(300))
                .andExpect(jsonPath("$.status").value("ok"));
    }

    @Test
    @WithMockUser(username = "user@example.com", roles = {"USER"})
    void adminMetrics_shouldReturnForbiddenForNonAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/metrics"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminMetrics_shouldReturnUnauthorizedForNoAuth() throws Exception {
        mockMvc.perform(get("/api/admin/metrics"))
                .andExpect(status().isUnauthorized());
    }
}