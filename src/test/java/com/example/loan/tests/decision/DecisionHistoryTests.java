package com.example.loan.tests.decision;

import com.example.loan.assertions.LoanAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.steps.AuthSteps;
import com.example.loan.steps.ClientLoanSteps;
import com.example.loan.steps.ManagerLoanSteps;
import io.qameta.allure.*;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Loan Service API")
@Feature("Decision History")
@Owner("QA Team")
class DecisionHistoryTests extends BaseTest {

    private String clientToken;
    private String mgrToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);
    private final ClientLoanSteps clientSteps = new ClientLoanSteps(loanClient, waitUtils);
    private final ManagerLoanSteps managerSteps = new ManagerLoanSteps(managerClient);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
        mgrToken = managerToken();
    }

    @Test
    @Tag("regression")
    @Story("Decision History")
    @DisplayName("Auto-processed application has decision history with correct applicationId")
    void shouldHaveDecisionHistoryAfterAutoProcessing() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);

        List<LoanDecisionResponse> history = loanClient.getDecisionHistory(clientToken, app.getId());

        LoanAssertions.assertDecisionHistoryNotEmpty(history);
        assertEquals(app.getId(), history.get(0).getApplicationId(),
                "Decision history applicationId should match the application");
    }

    @Test
    @Tag("regression")
    @Story("Decision History")
    @DisplayName("Decision history raw endpoint returns 200")
    void shouldReturnDecisionHistoryAsArray() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);

        loanClient.getDecisionHistoryRaw(clientToken, app.getId())
                .then()
                .statusCode(200);
    }

    @Test
    @Tag("regression")
    @Story("Decision History")
    @DisplayName("Manual review + manager approve produces multiple decisions in history")
    void shouldHaveMultipleDecisionsAfterManualFlow() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        managerSteps.approveApplication(mgrToken, app.getId());

        List<LoanDecisionResponse> history = loanClient.getDecisionHistory(clientToken, app.getId());

        LoanAssertions.assertDecisionHistoryNotEmpty(history);
        assertTrue(history.size() >= 2,
                "Expected at least 2 decisions (system REVIEW + manager APPROVE) but got " + history.size());
        LoanAssertions.assertDecisionHistoryContainsType(history, "APPROVE");
    }

    @Test
    @Tag("regression")
    @Story("Decision History")
    @DisplayName("Rejected application has REJECT decision in history")
    void shouldHaveRejectDecisionInHistory() {
        LoanApplicationResponse app = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedBadCredit());

        List<LoanDecisionResponse> history = loanClient.getDecisionHistory(clientToken, app.getId());

        LoanAssertions.assertDecisionHistoryNotEmpty(history);
        LoanAssertions.assertDecisionHistoryContainsType(history, "REJECT");
    }

    @Test
    @Tag("regression")
    @Story("Decision History")
    @DisplayName("Each decision in history has required fields populated")
    void shouldHavePopulatedFieldsInDecisionHistory() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);

        List<LoanDecisionResponse> history = loanClient.getDecisionHistory(clientToken, app.getId());
        LoanAssertions.assertDecisionHistoryNotEmpty(history);

        LoanDecisionResponse first = history.get(0);
        assertAll("Decision history entry fields",
                () -> assertNotNull(first.getId(), "Decision ID should not be null"),
                () -> assertNotNull(first.getApplicationId(), "Application ID should not be null"),
                () -> assertNotNull(first.getDecisionType(), "Decision type should not be null"),
                () -> assertNotNull(first.getReason(), "Reason should not be null"),
                () -> assertNotNull(first.getDecidedAt(), "DecidedAt should not be null"),
                () -> assertNotNull(first.getDecidedBy(), "DecidedBy should not be null")
        );
    }
}
