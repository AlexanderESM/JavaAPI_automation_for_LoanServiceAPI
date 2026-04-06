package com.example.loan.tests.concurrency;

import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.data.TestUsers;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.RegisterResponse;
import com.example.loan.steps.AuthSteps;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Loan Service API")
@Feature("Concurrency")
@Owner("QA Team")
class ConcurrencyTests extends BaseTest {

    private String clientToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
    }

    @Test
    @Tag("concurrency")
    @Tag("regression")
    @Story("Parallel Application Creation")
    @DisplayName("Multiple loan applications created in parallel all get unique IDs")
    void shouldCreateApplicationsConcurrently() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<Future<LoanApplicationResponse>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() ->
                    loanClient.createApplication(clientToken, LoanRequestTemplates.approved())));
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "Threads did not finish in time");

        Set<Long> ids = new ConcurrentSkipListSet<>();
        for (Future<LoanApplicationResponse> future : futures) {
            LoanApplicationResponse app = future.get();
            assertNotNull(app.getId(), "Application ID should not be null");
            ids.add(app.getId());
        }

        assertEquals(threadCount, ids.size(),
                "All " + threadCount + " applications should have unique IDs, got: " + ids);
    }

    @Test
    @Tag("concurrency")
    @Tag("regression")
    @Story("Parallel Read")
    @DisplayName("Parallel GET requests for same application return consistent data")
    void shouldReadApplicationConcurrently() throws Exception {
        LoanApplicationResponse created = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        Long appId = created.getId();

        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<Future<LoanApplicationResponse>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() ->
                    loanClient.getApplication(clientToken, appId)));
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "Threads did not finish in time");

        for (Future<LoanApplicationResponse> future : futures) {
            LoanApplicationResponse app = future.get();
            assertEquals(appId, app.getId(), "Application ID should match");
            assertEquals(created.getApplicantName(), app.getApplicantName(), "Applicant name should be consistent");
        }
    }

    @Test
    @Tag("concurrency")
    @Tag("regression")
    @Story("Parallel Registration")
    @DisplayName("Parallel user registrations all succeed with unique IDs")
    void shouldRegisterUsersConcurrently() throws Exception {
        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        List<Future<RegisterResponse>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> {
                RegisterRequest request = TestUsers.newClient();
                return authClient.register(request);
            }));
        }

        executor.shutdown();
        assertTrue(executor.awaitTermination(30, TimeUnit.SECONDS), "Threads did not finish in time");

        Set<Long> userIds = new ConcurrentSkipListSet<>();
        for (Future<RegisterResponse> future : futures) {
            RegisterResponse user = future.get();
            assertNotNull(user.getId(), "User ID should not be null");
            userIds.add(user.getId());
        }

        assertEquals(threadCount, userIds.size(),
                "All " + threadCount + " users should have unique IDs, got: " + userIds);
    }
}
