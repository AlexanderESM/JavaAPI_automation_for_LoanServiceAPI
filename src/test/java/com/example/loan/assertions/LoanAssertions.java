package com.example.loan.assertions;

import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.dto.response.StatusUpdateResponse;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public final class LoanAssertions {

    private static final Set<String> TERMINAL_STATUSES = Set.of(
            "APPROVED", "REJECTED", "MANUAL_REVIEW", "ISSUED", "CANCELLED", "PROCESSING_FAILED"
    );

    private LoanAssertions() {
    }

    public static void assertApplicationCreated(LoanApplicationResponse response, LoanApplicationRequest request) {
        assertAll("Application created",
                () -> assertNotNull(response.getId(), "Application ID should not be null"),
                () -> assertEquals(request.getRequestedAmount(), response.getRequestedAmount(), "Amount mismatch"),
                () -> assertEquals(request.getTermMonths(), response.getTermMonths(), "Term mismatch"),
                () -> assertNotNull(response.getStatus(), "Status should not be null")
        );
    }

    public static void assertApplicationStatus(LoanApplicationResponse response, String expectedStatus) {
        assertEquals(expectedStatus, response.getStatus(),
                "Expected status '" + expectedStatus + "' but got '" + response.getStatus()
                        + "' for application " + response.getId());
    }

    public static void assertFinalStatus(LoanApplicationResponse response) {
        assertTrue(TERMINAL_STATUSES.contains(response.getStatus()),
                "Expected terminal status but got: " + response.getStatus());
    }

    public static void assertDecisionExists(LoanDecisionResponse decision) {
        assertAll("Decision exists",
                () -> assertNotNull(decision, "Decision should not be null"),
                () -> assertNotNull(decision.getDecisionType(), "Decision type should not be null")
        );
    }

    public static void assertDecisionType(LoanDecisionResponse decision, String expectedType) {
        assertEquals(expectedType, decision.getDecisionType(),
                "Expected decision type '" + expectedType + "' but got '" + decision.getDecisionType() + "'");
    }

    public static void assertDecisionHistoryNotEmpty(List<LoanDecisionResponse> history) {
        assertNotNull(history, "Decision history should not be null");
        assertFalse(history.isEmpty(), "Decision history should not be empty");
    }

    public static void assertDecisionHistoryContainsType(List<LoanDecisionResponse> history, String expectedType) {
        assertDecisionHistoryNotEmpty(history);
        boolean found = history.stream()
                .anyMatch(d -> expectedType.equals(d.getDecisionType()));
        assertTrue(found, "Decision history should contain decision type '" + expectedType
                + "' but had: " + history.stream().map(LoanDecisionResponse::getDecisionType).toList());
    }

    public static void assertStatusTransition(StatusUpdateResponse response, String expectedPrevious, String expectedNew) {
        assertAll("Status transition",
                () -> assertNotNull(response.getApplicationId(), "Application ID should not be null"),
                () -> assertEquals(expectedPrevious, response.getPreviousStatus(), "Previous status mismatch"),
                () -> assertEquals(expectedNew, response.getNewStatus(), "New status mismatch")
        );
    }

    public static void assertApplicationApproved(LoanApplicationResponse response) {
        assertApplicationStatus(response, "APPROVED");
    }

    public static void assertApplicationRejected(LoanApplicationResponse response) {
        assertApplicationStatus(response, "REJECTED");
    }

    public static void assertApplicationManualReview(LoanApplicationResponse response) {
        assertApplicationStatus(response, "MANUAL_REVIEW");
    }
}
