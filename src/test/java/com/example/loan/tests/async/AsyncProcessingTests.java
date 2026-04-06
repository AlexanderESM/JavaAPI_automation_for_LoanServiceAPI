package com.example.loan.tests.async;

import com.example.loan.assertions.LoanAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.steps.AuthSteps;
import com.example.loan.steps.ClientLoanSteps;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Loan Service API")
@Feature("Async Processing")
@Owner("QA Team")
class AsyncProcessingTests extends BaseTest {

    private String clientToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);
    private final ClientLoanSteps clientSteps = new ClientLoanSteps(loanClient, waitUtils);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Application Processing")
    @DisplayName("Application reaches final status after async processing")
    void shouldReachFinalStatusAfterProcessing() {
        LoanApplicationResponse app = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        LoanApplicationResponse processed = waitUtils.waitForFinalStatus(app.getId(), clientToken);
        LoanAssertions.assertFinalStatus(processed);
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Application Processing")
    @DisplayName("Good application gets APPROVED status")
    void shouldApproveGoodApplication() {
        LoanApplicationResponse processed = clientSteps.createApprovedApplication(clientToken);
        LoanAssertions.assertApplicationApproved(processed);
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Application Processing")
    @DisplayName("Low income application gets REJECTED status")
    void shouldRejectLowIncomeApplication() {
        LoanApplicationResponse processed = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedLowIncome());
        LoanAssertions.assertApplicationRejected(processed);
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Application Processing")
    @DisplayName("Bad credit application gets REJECTED status")
    void shouldRejectBadCreditApplication() {
        LoanApplicationResponse processed = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedBadCredit());
        LoanAssertions.assertApplicationRejected(processed);
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Application Processing")
    @DisplayName("Unemployed application gets REJECTED status")
    void shouldRejectUnemployedApplication() {
        LoanApplicationResponse processed = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedUnemployed());
        LoanAssertions.assertApplicationRejected(processed);
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Decision Creation")
    @DisplayName("Decision is created after application processing")
    void shouldCreateDecisionAfterProcessing() {
        LoanDecisionResponse decision = clientSteps.createAndWaitForDecision(clientToken, LoanRequestTemplates.approved());
        LoanAssertions.assertDecisionExists(decision);
    }

    @Test
    @Tag("async")
    @Tag("regression")
    @Story("Application Processing")
    @DisplayName("Borderline application reaches MANUAL_REVIEW status")
    void shouldReachManualReviewStatus() {
        LoanApplicationResponse processed = clientSteps.createManualReviewApplication(clientToken);
        LoanAssertions.assertApplicationManualReview(processed);
    }
}
