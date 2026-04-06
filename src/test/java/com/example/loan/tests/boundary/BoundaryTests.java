package com.example.loan.tests.boundary;

import com.example.loan.assertions.ErrorAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.steps.AuthSteps;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Loan Service API")
@Feature("Boundary Validation")
@Owner("QA Team")
class BoundaryTests extends BaseTest {

    private String clientToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
    }

    private LoanApplicationRequest.LoanApplicationRequestBuilder validBase() {
        return LoanApplicationRequest.builder()
                .applicantName("Boundary Test")
                .age(30)
                .monthlyIncome(50000.0)
                .requestedAmount(5000.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD");
    }

    // --- requestedAmount boundaries ---

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Amount Boundaries")
    @DisplayName("requestedAmount=1000 (exact minimum) is accepted")
    void shouldAcceptMinimumAmount() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().requestedAmount(1000.0).build());
        ErrorAssertions.assertStatusCode(response, 201);
    }

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Amount Boundaries")
    @DisplayName("requestedAmount=999 (below minimum) is rejected with error body")
    void shouldRejectBelowMinimumAmount() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().requestedAmount(999.0).build());
        ErrorAssertions.assertValidationErrorWithBody(response);
        ErrorAssertions.assertErrorMessageContains(response, "at least 1000");
    }

    // --- termMonths boundaries ---

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Term Boundaries")
    @DisplayName("termMonths=6 (exact minimum) is accepted")
    void shouldAcceptMinimumTerm() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().termMonths(6).build());
        ErrorAssertions.assertStatusCode(response, 201);
    }

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Term Boundaries")
    @DisplayName("termMonths=5 (below minimum) is rejected with error body")
    void shouldRejectBelowMinimumTerm() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().termMonths(5).build());
        ErrorAssertions.assertValidationErrorWithBody(response);
        ErrorAssertions.assertErrorMessageContains(response, "6 months");
    }

    // --- age boundaries ---

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Age Boundaries")
    @DisplayName("age=1 (minimum valid) is accepted")
    void shouldAcceptMinimumAge() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().age(1).build());
        ErrorAssertions.assertStatusCode(response, 201);
    }

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Age Boundaries")
    @DisplayName("age=120 (maximum valid) is accepted")
    void shouldAcceptMaximumAge() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().age(120).build());
        ErrorAssertions.assertStatusCode(response, 201);
    }

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Age Boundaries")
    @DisplayName("age=121 (above maximum) is rejected with error body")
    void shouldRejectAboveMaximumAge() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().age(121).build());
        ErrorAssertions.assertValidationErrorWithBody(response);
        ErrorAssertions.assertErrorMessageContains(response, "at most 120");
    }

    // --- 100x income business rule ---

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Income Rule")
    @DisplayName("requestedAmount = 100x monthlyIncome (exact boundary) is accepted")
    void shouldAcceptAmountAtExactIncomeLimit() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().monthlyIncome(100.0).requestedAmount(10000.0).build());
        ErrorAssertions.assertStatusCode(response, 201);
    }

    @Test
    @Tag("boundary")
    @Tag("regression")
    @Story("Income Rule")
    @DisplayName("requestedAmount = 100x monthlyIncome + 1 (over boundary) is rejected with error body")
    void shouldRejectAmountOverIncomeLimit() {
        Response response = loanClient.createApplicationRaw(clientToken,
                validBase().monthlyIncome(100.0).requestedAmount(10001.0).build());
        ErrorAssertions.assertValidationErrorWithBody(response);
        ErrorAssertions.assertErrorMessageContains(response, "100x monthly income");
    }
}
