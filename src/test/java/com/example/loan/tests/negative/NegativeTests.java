package com.example.loan.tests.negative;

import com.example.loan.assertions.AuthAssertions;
import com.example.loan.assertions.ErrorAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.data.TestDataFactory;
import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.dto.request.LoginRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.steps.AuthSteps;
import com.example.loan.steps.ClientLoanSteps;
import com.example.loan.steps.ManagerLoanSteps;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Loan Service API")
@Feature("Negative Scenarios")
@Owner("QA Team")
class NegativeTests extends BaseTest {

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

    // --- Authentication errors ---

    @Test
    @Tag("negative")
    @Tag("security")
    @Story("Authentication Errors")
    @DisplayName("Login with empty credentials")
    void shouldRejectEmptyCredentials() {
        Response response = authClient.loginRaw(LoginRequest.builder().build());
        int status = response.getStatusCode();
        assertTrue(status == 400 || status == 401,
                "Expected 400 or 401 but got " + status);
    }

    // --- Authorization errors ---

    @Test
    @Tag("negative")
    @Tag("security")
    @Story("Authorization Errors")
    @DisplayName("Access application without token returns 401")
    void shouldRejectRequestWithoutToken() {
        Response response = loanClient.getApplicationRaw("", 1L);
        AuthAssertions.assertUnauthorized(response);
    }

    @Test
    @Tag("negative")
    @Tag("security")
    @Story("Authorization Errors")
    @DisplayName("Access application with invalid token returns 401")
    void shouldRejectInvalidToken() {
        Response response = loanClient.getApplicationRaw("invalid.jwt.token", 1L);
        AuthAssertions.assertUnauthorized(response);
    }

    // --- Validation errors with body validation ---

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with negative amount returns validation error with body")
    void shouldRejectNegativeAmount() {
        Response response = loanClient.createApplicationRaw(clientToken, LoanRequestTemplates.negativeAmount());
        ErrorAssertions.assertValidationErrorWithBody(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with too short term returns validation error with body")
    void shouldRejectTooShortTerm() {
        Response response = loanClient.createApplicationRaw(clientToken, LoanRequestTemplates.termTooShort());
        ErrorAssertions.assertValidationErrorWithBody(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with invalid age returns validation error with body")
    void shouldRejectInvalidAge() {
        Response response = loanClient.createApplicationRaw(clientToken, LoanRequestTemplates.invalidAge());
        ErrorAssertions.assertValidationErrorWithBody(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with missing required fields returns validation error with body")
    void shouldRejectMissingFields() {
        Response response = loanClient.createApplicationRaw(clientToken, LoanRequestTemplates.missingRequiredFields());
        ErrorAssertions.assertValidationErrorWithBody(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with amount below minimum returns validation error with body")
    void shouldRejectTooSmallAmount() {
        Response response = loanClient.createApplicationRaw(clientToken, LoanRequestTemplates.tooSmallAmount());
        ErrorAssertions.assertValidationErrorWithBody(response);
    }

    // --- Malformed JSON ---

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with malformed JSON body returns error")
    void shouldRejectMalformedJson() {
        Response response = loanClient.createApplicationRawString(clientToken, TestDataFactory.malformedJsonBody());
        int status = response.getStatusCode();
        assertTrue(status == 400 || status == 415 || status == 500,
                "Expected error for malformed JSON but got " + status);
    }

    // --- Invalid enum values ---

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Validation Errors")
    @DisplayName("Create application with invalid enum values returns error")
    void shouldRejectInvalidEnums() {
        Response response = loanClient.createApplicationRaw(clientToken, TestDataFactory.invalidEnumPayload());
        int status = response.getStatusCode();
        assertTrue(status == 400 || status == 422 || status == 500,
                "Expected error for invalid enums but got " + status);
    }

    // --- Not found with body validation ---

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Not Found")
    @DisplayName("Get non-existent application returns 404 with error body")
    void shouldReturn404ForNonExistentApplication() {
        Response response = loanClient.getApplicationRaw(clientToken, 999999L);
        ErrorAssertions.assertNotFoundWithBody(response, "/api/loan-applications/999999");
    }

    // --- Forbidden owner access ---

    @Test
    @Tag("negative")
    @Tag("security")
    @Story("Forbidden Access")
    @DisplayName("Client cannot access another client's application")
    void shouldForbidAccessToOtherClientApplication() {
        var created = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());

        String otherClientToken = authSteps.registerAndLoginClient().getToken();
        Response response = loanClient.getApplicationRaw(otherClientToken, created.getId());

        int status = response.getStatusCode();
        assertTrue(status == 403 || status == 404,
                "Expected 403 or 404 for cross-client access but got " + status);
    }

    // --- Client cannot perform manager actions ---

    @Test
    @Tag("negative")
    @Tag("security")
    @Story("Authorization Errors")
    @DisplayName("Client cannot make manager decisions")
    void shouldForbidClientFromMakingDecisions() {
        var app = loanClient.createApplication(clientToken, LoanRequestTemplates.manualReview());
        waitUtils.waitForFinalStatus(app.getId(), clientToken);

        Response response = managerClient.makeDecisionRaw(clientToken, app.getId(), LoanRequestTemplates.approveDecision());
        AuthAssertions.assertForbidden(response);
    }

    // --- Invalid transitions with error body validation ---

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Invalid Transitions")
    @DisplayName("Cannot issue a rejected application")
    void shouldRejectIssuingRejectedApplication() {
        LoanApplicationResponse app = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedBadCredit());

        Response response = managerClient.issueLoanRaw(mgrToken, app.getId());
        ErrorAssertions.assertTransitionError(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Invalid Transitions")
    @DisplayName("Cannot make decision on auto-approved application")
    void shouldRejectDecisionOnApprovedApplication() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);

        Response response = managerClient.makeDecisionRaw(mgrToken, app.getId(), LoanRequestTemplates.approveDecision());
        ErrorAssertions.assertTransitionError(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Invalid Transitions")
    @DisplayName("Cannot cancel an already issued application")
    void shouldRejectCancelOfIssuedApplication() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        managerSteps.approveApplication(mgrToken, app.getId());
        managerSteps.issueLoan(mgrToken, app.getId());

        Response response = loanClient.cancelApplicationRaw(clientToken, app.getId());
        ErrorAssertions.assertTransitionError(response);
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Invalid Transitions")
    @DisplayName("Cannot make duplicate decision on manual review application")
    void shouldRejectDuplicateDecision() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        managerSteps.approveApplication(mgrToken, app.getId());

        Response response = managerClient.makeDecisionRaw(mgrToken, app.getId(), LoanRequestTemplates.approveDecision());
        ErrorAssertions.assertTransitionError(response);
    }

    // --- Business rule error message validation ---

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Business Rule Messages")
    @DisplayName("100x income rule returns specific error message")
    void shouldReturnIncomeRuleMessage() {
        Response response = loanClient.createApplicationRaw(clientToken,
                LoanApplicationRequest.builder()
                        .applicantName("Income Rule")
                        .age(30)
                        .monthlyIncome(100.0)
                        .requestedAmount(10001.0)
                        .termMonths(12)
                        .employmentStatus("EMPLOYED")
                        .creditHistoryStatus("GOOD")
                        .build());
        ErrorAssertions.assertValidationErrorWithBody(response);
        ErrorAssertions.assertErrorMessageContains(response, "100x monthly income");
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Business Rule Messages")
    @DisplayName("Issuing rejected application returns specific transition message")
    void shouldReturnIssueRejectedMessage() {
        LoanApplicationResponse app = clientSteps.createAndWait(clientToken, LoanRequestTemplates.rejectedBadCredit());

        Response response = managerClient.issueLoanRaw(mgrToken, app.getId());
        ErrorAssertions.assertTransitionError(response);
        ErrorAssertions.assertErrorMessageContains(response, "only approved");
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Business Rule Messages")
    @DisplayName("Decision on non-MANUAL_REVIEW application returns specific message")
    void shouldReturnDecisionOnWrongStatusMessage() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);

        Response response = managerClient.makeDecisionRaw(mgrToken, app.getId(), LoanRequestTemplates.approveDecision());
        ErrorAssertions.assertTransitionError(response);
        ErrorAssertions.assertErrorMessageContains(response, "manual_review");
    }

    @Test
    @Tag("negative")
    @Tag("regression")
    @Story("Business Rule Messages")
    @DisplayName("Canceling issued application returns specific cancel message")
    void shouldReturnCancelIssuedMessage() {
        LoanApplicationResponse app = clientSteps.createManualReviewApplication(clientToken);
        Assumptions.assumeTrue("MANUAL_REVIEW".equals(app.getStatus()),
                "Application did not reach MANUAL_REVIEW, got: " + app.getStatus());

        managerSteps.approveApplication(mgrToken, app.getId());
        managerSteps.issueLoan(mgrToken, app.getId());

        Response response = loanClient.cancelApplicationRaw(clientToken, app.getId());
        ErrorAssertions.assertTransitionError(response);
        ErrorAssertions.assertErrorMessageContains(response, "cannot cancel");
    }
}
