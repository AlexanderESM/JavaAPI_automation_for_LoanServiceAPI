package com.example.loan.tests.regression;

import com.example.loan.assertions.LoanAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.dto.response.StatusUpdateResponse;
import com.example.loan.steps.AuthSteps;
import com.example.loan.steps.ClientLoanSteps;
import com.example.loan.steps.ManagerLoanSteps;
import io.qameta.allure.*;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("Loan Service API")
@Feature("End-to-End Regression")
@Owner("QA Team")
class RegressionTests extends BaseTest {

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
    @Tag("smoke")
    @Story("Full Lifecycle")
    @DisplayName("E2E: Auto-approved application lifecycle")
    void shouldProcessAutoApprovedApplication() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);
        LoanAssertions.assertApplicationApproved(app);

        LoanDecisionResponse decision = waitUtils.waitForDecision(app.getId(), clientToken);
        LoanAssertions.assertDecisionExists(decision);
    }

    @Test
    @Tag("regression")
    @Story("Full Lifecycle")
    @DisplayName("E2E: Manual review -> manager approve -> issue loan")
    void shouldCompleteManualApprovalFlow() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        managerSteps.approveApplication(mgrToken, app.getId());
        StatusUpdateResponse issued = managerSteps.issueLoan(mgrToken, app.getId());
        LoanAssertions.assertStatusTransition(issued, "APPROVED", "ISSUED");
    }

    @Test
    @Tag("regression")
    @Story("Full Lifecycle")
    @DisplayName("E2E: Rejected application lifecycle")
    void shouldProcessRejectedApplication() {
        LoanApplicationResponse app = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedBadCredit());
        LoanAssertions.assertApplicationRejected(app);
    }

    @Test
    @Tag("regression")
    @Story("Full Lifecycle")
    @DisplayName("E2E: Multiple applications for same client")
    void shouldHandleMultipleApplications() {
        LoanApplicationResponse approved = clientSteps.createApprovedApplication(clientToken);
        LoanApplicationResponse rejected = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedLowIncome());

        LoanAssertions.assertApplicationApproved(approved);
        LoanAssertions.assertApplicationRejected(rejected);
    }

    @Test
    @Tag("regression")
    @Story("Full Lifecycle")
    @DisplayName("E2E: Cancel application with typed response")
    void shouldCancelApplication() {
        LoanApplicationResponse app = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        StatusUpdateResponse cancel = loanClient.cancelApplication(clientToken, app.getId());
        assertEquals("CANCELLED", cancel.getNewStatus(),
                "Application should transition to CANCELLED");
    }
}
