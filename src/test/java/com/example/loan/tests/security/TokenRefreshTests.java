package com.example.loan.tests.security;

import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.data.TestUsers;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.utils.JwtTestUtils;
import com.example.loan.steps.AuthSteps;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Loan Service API")
@Feature("Token Refresh")
@Owner("QA Team")
class TokenRefreshTests extends BaseTest {

    private final AuthSteps authSteps = new AuthSteps(authClient);

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("Token Lifecycle")
    @DisplayName("Fresh token from TokenProvider works for API calls")
    void shouldObtainWorkingToken() {
        RegisterRequest request = TestUsers.newClient();
        authClient.register(request);

        String token = tokenProvider.getToken(request.getUsername(), request.getPassword());
        assertNotNull(token);
        assertFalse(token.isBlank());

        Response response = loanClient.getMyApplicationsRaw(token);
        assertEquals(200, response.getStatusCode(),
                "API call with fresh token should succeed");
    }

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("Token Lifecycle")
    @DisplayName("Full token lifecycle: obtain → use → refresh → use again")
    void shouldRefreshTokenAndContinueWorking() {
        RegisterRequest request = TestUsers.newClient();
        authClient.register(request);

        String originalToken = tokenProvider.getToken(request.getUsername(), request.getPassword());

        LoanApplicationResponse app = loanClient.createApplication(originalToken, LoanRequestTemplates.approved());
        assertNotNull(app.getId(), "First call with original token should work");

        String refreshedToken = tokenProvider.refreshToken(request.getUsername());
        assertNotNull(refreshedToken);

        Response response = loanClient.getApplicationRaw(refreshedToken, app.getId());
        assertEquals(200, response.getStatusCode(),
                "API call with refreshed token should succeed");
    }

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("Token Lifecycle")
    @DisplayName("getToken returns cached token on second call (no re-auth)")
    void shouldReturnCachedTokenOnSecondCall() {
        RegisterRequest request = TestUsers.newClient();
        authClient.register(request);

        String first = tokenProvider.getToken(request.getUsername(), request.getPassword());
        String second = tokenProvider.getToken(request.getUsername(), request.getPassword());

        assertSame(first, second, "Second call should return exact same cached token object");
    }

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("Token Lifecycle")
    @DisplayName("refreshToken on unknown user throws IllegalStateException")
    void shouldFailRefreshForUnknownUser() {
        assertThrows(IllegalStateException.class,
                () -> tokenProvider.refreshToken("nonexistent_user_" + System.currentTimeMillis()),
                "refreshToken should throw for user with no cached credentials");
    }

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("Token Lifecycle")
    @DisplayName("Expired/invalid token gets 401 from API")
    void shouldGet401WithExpiredToken() {
        String expiredToken = JwtTestUtils.generateExpiredToken("nonexistent_user");

        Response response = loanClient.getMyApplicationsRaw(expiredToken);
        assertEquals(401, response.getStatusCode());
    }

    @Test
    @Tag("security")
    @Tag("concurrency")
    @Story("Token Lifecycle")
    @DisplayName("Concurrent getToken calls for same user return same cached token")
    void shouldHandleConcurrentTokenRequests() throws Exception {
        RegisterRequest request = TestUsers.newClient();
        authClient.register(request);

        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() ->
                    tokenProvider.getToken(request.getUsername(), request.getPassword())));
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS));

        String firstToken = futures.get(0).get();
        for (Future<String> future : futures) {
            assertEquals(firstToken, future.get(),
                    "All concurrent calls should return the same cached token");
        }
    }
}
