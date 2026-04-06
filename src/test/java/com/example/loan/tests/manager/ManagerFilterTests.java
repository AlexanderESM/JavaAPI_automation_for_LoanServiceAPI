package com.example.loan.tests.manager;

import com.example.loan.assertions.PageAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.steps.AuthSteps;
import com.example.loan.steps.ClientLoanSteps;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Loan Service API")
@Feature("Manager Filter")
@Owner("QA Team")
class ManagerFilterTests extends BaseTest {

    private String clientToken;
    private String mgrToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);
    private final ClientLoanSteps clientSteps = new ClientLoanSteps(loanClient, waitUtils);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
        mgrToken = managerToken();
    }

    @Test
    @Tag("regression")
    @Story("Manager Filter")
    @DisplayName("Manager filters applications by APPROVED status")
    void shouldFilterByApprovedStatus() {
        clientSteps.createApprovedApplication(clientToken);

        Response response = managerClient.getApplicationsByStatusRaw(mgrToken, "APPROVED", 0, 10);
        PageAssertions.assertPageHasContent(response);
        PageAssertions.assertAllContentHasStatus(response, "APPROVED");
    }

    @Test
    @Tag("regression")
    @Story("Manager Filter")
    @DisplayName("Manager filters applications by REJECTED status")
    void shouldFilterByRejectedStatus() {
        clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedBadCredit());

        Response response = managerClient.getApplicationsByStatusRaw(mgrToken, "REJECTED", 0, 10);
        PageAssertions.assertPageHasContent(response);
        PageAssertions.assertAllContentHasStatus(response, "REJECTED");
    }

    @Test
    @Tag("regression")
    @Story("Manager Filter")
    @DisplayName("Manager filters applications by MANUAL_REVIEW status")
    void shouldFilterByManualReviewStatus() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        Response response = managerClient.getApplicationsByStatusRaw(mgrToken, "MANUAL_REVIEW", 0, 10);
        PageAssertions.assertPageHasContent(response);
        PageAssertions.assertAllContentHasStatus(response, "MANUAL_REVIEW");
    }
}
