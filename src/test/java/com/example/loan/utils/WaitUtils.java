package com.example.loan.utils;

import com.example.loan.clients.LoanApplicationApiClient;
import com.example.loan.config.TestConfig;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import io.qameta.allure.Step;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.Set;

import static org.awaitility.Awaitility.await;

public class WaitUtils {

    private static final Logger log = LoggerFactory.getLogger(WaitUtils.class);

    private final LoanApplicationApiClient loanClient;
    private final Duration timeout;
    private final Duration pollInterval;

    private static final Set<String> TERMINAL_STATUSES = Set.of(
            "APPROVED", "REJECTED", "MANUAL_REVIEW", "ISSUED", "CANCELLED", "PROCESSING_FAILED"
    );

    public WaitUtils(LoanApplicationApiClient loanClient) {
        this.loanClient = loanClient;
        this.timeout = Duration.ofSeconds(TestConfig.config().asyncTimeoutSeconds());
        this.pollInterval = Duration.ofMillis(TestConfig.config().asyncPollIntervalMillis());
    }

    @Step("Wait for application {applicationId} to reach final status")
    public LoanApplicationResponse waitForFinalStatus(Long applicationId, String token) {
        log.info("Waiting for application {} to reach terminal status (timeout: {}s)", applicationId, timeout.getSeconds());
        return await()
                .alias("Application " + applicationId + " terminal status")
                .atMost(timeout)
                .pollInterval(pollInterval)
                .until(() -> {
                    LoanApplicationResponse app = loanClient.getApplication(token, applicationId);
                    log.debug("Application {} current status: {}", applicationId, app.getStatus());
                    return app;
                }, app -> TERMINAL_STATUSES.contains(app.getStatus()));
    }

    @Step("Wait for decision on application {applicationId}")
    public LoanDecisionResponse waitForDecision(Long applicationId, String token) {
        log.info("Waiting for decision on application {}", applicationId);
        return await()
                .alias("Decision for application " + applicationId)
                .atMost(timeout)
                .pollInterval(pollInterval)
                .until(() -> {
                    try {
                        return loanClient.getDecision(token, applicationId);
                    } catch (Exception e) {
                        return null;
                    }
                }, decision -> decision != null && decision.getDecisionType() != null);
    }
}
