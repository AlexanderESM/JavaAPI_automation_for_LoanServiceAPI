package com.example.loan.utils;

import com.example.loan.clients.AuthApiClient;
import com.example.loan.dto.request.LoginRequest;
import com.example.loan.dto.response.LoginResponse;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TokenProvider {

    private static final Logger log = LoggerFactory.getLogger(TokenProvider.class);
    private static final long TOKEN_TTL_SECONDS = 20 * 60;

    private record CachedToken(String token, String password, Instant expiresAt) {
        boolean isExpired() {
            return Instant.now().isAfter(expiresAt);
        }
    }

    private static final Map<String, CachedToken> TOKEN_CACHE = new ConcurrentHashMap<>();

    private final AuthApiClient authClient;

    public TokenProvider(AuthApiClient authClient) {
        this.authClient = authClient;
    }

    @Step("Get token for user: {username}")
    public String getToken(String username, String password) {
        CachedToken result = TOKEN_CACHE.compute(username, (key, cached) -> {
            if (cached != null && !cached.isExpired()) {
                return cached;
            }
            log.info("Obtaining fresh token for user: {} ({})", key,
                    cached == null ? "first login" : "token expired");
            String token = authenticate(key, password);
            return new CachedToken(token, password, Instant.now().plusSeconds(TOKEN_TTL_SECONDS));
        });
        return result.token;
    }

    @Step("Refresh token for user: {username}")
    public String refreshToken(String username) {
        CachedToken result = TOKEN_CACHE.compute(username, (key, cached) -> {
            if (cached == null) {
                throw new IllegalStateException("No cached credentials for user: " + key);
            }
            log.info("Refreshing token for user: {}", key);
            String token = authenticate(key, cached.password);
            return new CachedToken(token, cached.password, Instant.now().plusSeconds(TOKEN_TTL_SECONDS));
        });
        return result.token;
    }

    private String authenticate(String username, String password) {
        LoginResponse login = authClient.login(LoginRequest.builder()
                .username(username)
                .password(password)
                .build());
        return login.getToken();
    }
}
