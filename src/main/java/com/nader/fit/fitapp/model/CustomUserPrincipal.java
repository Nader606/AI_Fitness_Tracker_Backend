package com.nader.fit.fitapp.model;

import lombok.Builder;
import lombok.Value;

import java.util.Set;

@Value
@Builder
public class CustomUserPrincipal {
    String userId;
    String email;
    String fullName;
    String username;
    Set<String> roles; // e.g., ["USER", "ADMIN"]
}