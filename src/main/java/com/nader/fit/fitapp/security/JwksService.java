package com.nader.fit.fitapp.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Slf4j
public class JwksService {

    private final URI jwksUri;
    private final Duration cacheTtl;
    private final HttpClient httpClient;
    private volatile JWKSet jwkSet;
    private volatile Instant lastFetched;

    public JwksService(String jwksUrl, Duration cacheTtl) {
        this.jwksUri = URI.create(jwksUrl);
        this.cacheTtl = cacheTtl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public synchronized void refresh() {
        try {
            log.debug("Fetching JWKS from {}", jwksUri);
            HttpRequest request = HttpRequest.newBuilder(jwksUri)
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() / 100 != 2) {
                throw new IllegalStateException("Failed to fetch JWKS: HTTP " + response.statusCode());
            }

            // Validate JSON format quickly before parsing
            new ObjectMapper().readValue(response.body(), JsonNode.class);

            this.jwkSet = JWKSet.parse(response.body());
            this.lastFetched = Instant.now();
            log.info("JWKS fetched and cached. Keys: {}", this.jwkSet.getKeys().size());
        } catch (Exception e) {
            log.error("Error refreshing JWKS", e);
            throw new IllegalStateException("Unable to refresh JWKS", e);
        }
    }

    private boolean isCacheStale() {
        return jwkSet == null || lastFetched == null || Instant.now().isAfter(lastFetched.plus(cacheTtl));
    }

    public Optional<RSAKey> getRsaKeyById(String kid) {
        if (isCacheStale()) {
            refresh();
        }
        RSAKey key = jwkSet.getKeys().stream()
                .filter(k -> kid.equals(k.getKeyID()))
                .findFirst()
                .map(k -> (RSAKey) k)
                .orElse(null);
        if (key == null) {
            log.warn("Key with kid={} not found in cached JWKS, attempting refresh", kid);
            refresh();
            key = jwkSet.getKeys().stream()
                    .filter(k -> kid.equals(k.getKeyID()))
                    .findFirst()
                    .map(k -> (RSAKey) k)
                    .orElse(null);
        }
        return Optional.ofNullable(key);
    }

    public Map<String, Object> rawJwks() {
        return jwkSet != null ? jwkSet.toJSONObject() : Map.of();
    }
}