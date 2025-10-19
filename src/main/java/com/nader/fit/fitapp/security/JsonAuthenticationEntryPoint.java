package com.nader.fit.fitapp.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;
import java.time.Instant;

@Slf4j
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         org.springframework.security.core.AuthenticationException authException)
            throws IOException, ServletException {
        writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                "unauthorized", authException.getMessage());
    }

    public void writeError(HttpServletResponse response, int status, String code, String message) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        var payload = ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(status)
                .code(code)
                .message(message)
                .path(response instanceof jakarta.servlet.http.HttpServletResponse ? null : null)
                .build();
        mapper.writeValue(response.getOutputStream(), payload);
    }

    @Value
    @Builder
    @AllArgsConstructor
    static class ErrorResponse {
        String timestamp;
        int status;
        String code;
        String message;
        String path;
    }
}