package com.example.loan.tests.manager;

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

@Epic("Loan Service API")
@Feature("Loan Management - Manager")
@Owner("QA Team")
class ManagerLoanTests extends BaseTest {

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
    @Story("Manager Decision")
    @DisplayName("Manager approves manual review application")
    void shouldApproveManualReviewApplication() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        LoanDecisionResponse decision = managerSteps.approveApplication(mgrToken, app.getId());
        LoanAssertions.assertDecisionType(decision, "APPROVE");
    }

    @Test
    @Tag("regression")
    @Story("Manager Decision")
    @DisplayName("Manager rejects manual review application")
    void shouldRejectManualReviewApplication() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        LoanDecisionResponse decision = managerSteps.rejectApplication(mgrToken, app.getId());
        LoanAssertions.assertDecisionType(decision, "REJECT");
    }

    @Test
    @Tag("regression")
    @Story("Loan Issuance")
    @DisplayName("Manager issues approved loan with typed response")
    void shouldIssueLoanAfterApproval() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        managerSteps.approveApplication(mgrToken, app.getId());
        StatusUpdateResponse issued = managerSteps.issueLoan(mgrToken, app.getId());
        LoanAssertions.assertStatusTransition(issued, "APPROVED", "ISSUED");
    }

    @Test
    @Tag("regression")
    @Story("Manager View")
    @DisplayName("Manager can view all applications")
    void shouldViewAllApplicationsAsManager() {
        loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        managerClient.getAllApplicationsRaw(mgrToken)
                .then()
                .statusCode(200);
    }
}
