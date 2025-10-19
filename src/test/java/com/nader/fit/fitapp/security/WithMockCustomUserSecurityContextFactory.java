package com.nader.fit.fitapp.security;

import com.nader.fit.fitapp.model.CustomUserPrincipal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithSecurityContextFactory;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class WithMockCustomUserSecurityContextFactory implements WithSecurityContextFactory<WithMockCustomUser> {

    @Override
    public SecurityContext createSecurityContext(WithMockCustomUser annotation) {
        SecurityContext context = SecurityContextHolder.createEmptyContext();

        Set<String> roles = Arrays.stream(annotation.roles()).collect(Collectors.toSet());

        CustomUserPrincipal principal = CustomUserPrincipal.builder()
                .userId(annotation.userId())
                .email(annotation.email())
                .fullName(annotation.fullName())
                .roles(roles)
                .build();

        var authorities = roles.stream()
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());

        Authentication auth = new UsernamePasswordAuthenticationToken(
                principal, "password", authorities);

        context.setAuthentication(auth);
        return context;
    }
}