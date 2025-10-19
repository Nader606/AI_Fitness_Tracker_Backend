package com.nader.fit.fitapp.security;

import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nader.fit.fitapp.security.ClerkJwtValidator.JwtValidationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final ClerkJwtValidator validator;
    private final JsonAuthenticationEntryPoint entryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        try {
            String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
            if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
                chain.doFilter(request, response);
                return;
            }

            String token = authHeader.substring(7).trim();
            var result = validator.validate(token);

            var authorities = result.authorities().stream()
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toSet());

            CustomUserPrincipal principal = result.principal();

            AbstractAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                    principal, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            org.springframework.security.core.context.SecurityContextHolder.getContext()
                    .setAuthentication(authentication);

            chain.doFilter(request, response);
        } catch (JwtValidationException e) {
            log.debug("JWT validation failed: {}", e.getMessage());
            entryPoint.writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "invalid_token", e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error in JWT filter", e);
            entryPoint.writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "auth_error", "Authentication error");
        }
    }
}