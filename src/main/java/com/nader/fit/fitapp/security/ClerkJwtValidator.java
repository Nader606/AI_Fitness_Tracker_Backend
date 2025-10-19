package com.nader.fit.fitapp.security;

import com.nader.fit.fitapp.model.CustomUserPrincipal;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.security.interfaces.RSAPublicKey;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class ClerkJwtValidator {

    private final JwksService jwksService;
    private final String expectedIssuer;
    private final Set<String> allowedAudiences; // Optional

    public ValidationResult validate(String token) throws JwtValidationException {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);

            if (!JWSAlgorithm.RS256.equals(signedJWT.getHeader().getAlgorithm())) {
                throw new JwtValidationException("Unsupported JWS algorithm");
            }

            String kid = signedJWT.getHeader().getKeyID();
            if (!StringUtils.hasText(kid)) {
                throw new JwtValidationException("Missing kid in token header");
            }

            RSAKey rsaKey = jwksService.getRsaKeyById(kid)
                    .orElseThrow(() -> new JwtValidationException("Public key not found for kid=" + kid));

            RSAPublicKey publicKey = rsaKey.toRSAPublicKey();
            JWSVerifier verifier = new RSASSAVerifier(publicKey);

            if (!signedJWT.verify(verifier)) {
                throw new JwtValidationException("Invalid token signature");
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            validateTimestamps(claims);
            validateIssuer(claims);
            validateAudience(claims);

            CustomUserPrincipal principal = toPrincipal(claims);
            var authorities = toAuthorities(claims);

            return new ValidationResult(principal, authorities);
        } catch (ParseException e) {
            throw new JwtValidationException("Malformed JWT", e);
        } catch (JwtValidationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error validating JWT", e);
            throw new JwtValidationException("Token validation error", e);
        }
    }

    private void validateTimestamps(JWTClaimsSet claims) throws JwtValidationException {
        Date now = Date.from(Instant.now());
        Date exp = claims.getExpirationTime();
        Date nbf = claims.getNotBeforeTime();

        if (exp == null || now.after(exp)) {
            throw new JwtValidationException("Token expired");
        }
        if (nbf != null && now.before(nbf)) {
            throw new JwtValidationException("Token not valid yet");
        }
    }

    private void validateIssuer(JWTClaimsSet claims) throws JwtValidationException {
        String iss = claims.getIssuer();
        if (StringUtils.hasText(expectedIssuer) && !expectedIssuer.equals(iss)) {
            throw new JwtValidationException("Invalid issuer");
        }
    }

    private void validateAudience(JWTClaimsSet claims) throws JwtValidationException {
        if (allowedAudiences == null || allowedAudiences.isEmpty()) return;
        List<String> aud = claims.getAudience();
        if (aud == null || aud.isEmpty() || Collections.disjoint(aud, allowedAudiences)) {
            throw new JwtValidationException("Invalid audience");
        }
    }

    // java
    private CustomUserPrincipal toPrincipal(JWTClaimsSet claims) throws ParseException {
        String userId = claims.getSubject();

        // Prefer custom session-token claims you added in Clerk
        String email = firstNonBlank(
                claims.getStringClaim("primaryEmail"),     // custom claim from Clerk template
                claims.getStringClaim("email"),            // OIDC
                claims.getStringClaim("email_address"),     // common alternative
                claims.getStringClaim("primary_email_address")
        );

        String username = firstNonBlank(
                claims.getStringClaim("username")
        );

        String fullName = firstNonBlank(
                claims.getStringClaim("fullName"),         // custom claim from Clerk template
                claims.getStringClaim("name"),             // OIDC
                buildFullName(
                        firstNonBlank(claims.getStringClaim("first_name"), claims.getStringClaim("given_name")),
                        firstNonBlank(claims.getStringClaim("last_name"), claims.getStringClaim("family_name"))
                )
        );

        // Roles: keep default USER; merge custom roles array if you add it
        Set<String> roles = new HashSet<>();
        roles.add("USER");
        List<String> rolesClaim = getStringListClaim(claims, "roles"); // if you add "roles" as an array claim
        if (rolesClaim != null && !rolesClaim.isEmpty()) {
            roles.addAll(rolesClaim.stream().map(this::normalizeRole).collect(Collectors.toSet()));
        }

        return CustomUserPrincipal.builder()
                .userId(userId)
                .email(email)
                .username(username) // may be null if not included
                .fullName(isBlank(fullName) ? null : fullName)
                .roles(roles)
                .build();
    }

    private Collection<String> toAuthorities(JWTClaimsSet claims) throws ParseException {
        CustomUserPrincipal principal = toPrincipal(claims);
        return principal.getRoles().stream()
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .collect(Collectors.toSet());
    }

    private List<String> getStringListClaim(JWTClaimsSet claims, String name) {
        try {
            List<Object> raw = claims.getListClaim(name);
            if (raw == null) return null;
            return raw.stream().filter(Objects::nonNull).map(Object::toString).collect(Collectors.toList());
        } catch (Exception e) {
            return null;
        }
    }

    private String normalizeRole(String role) {
        String r = role.trim().toUpperCase(Locale.ROOT);
        return r.startsWith("ROLE_") ? r.substring("ROLE_".length()) : r;
    }

    private static String firstNonBlank(String... values) {
        if (values == null) return null;
        for (String v : values) {
            if (v != null && !v.isBlank()) return v;
        }
        return null;
    }

    private static String buildFullName(String first, String last) {
        String f = first == null ? "" : first.trim();
        String l = last == null ? "" : last.trim();
        String joined = (f + " " + l).trim();
        return joined.isEmpty() ? null : joined;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    public record ValidationResult(CustomUserPrincipal principal, Collection<String> authorities) {}

    public static class JwtValidationException extends Exception {
        public JwtValidationException(String msg) { super(msg); }
        public JwtValidationException(String msg, Throwable t) { super(msg, t); }
    }
}