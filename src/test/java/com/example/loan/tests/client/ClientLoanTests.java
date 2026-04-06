package com.example.loan.tests.client;

import com.example.loan.assertions.LoanAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.steps.AuthSteps;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

@Epic("Loan Service API")
@Feature("Loan Applications - Client")
@Owner("QA Team")
class ClientLoanTests extends BaseTest {

    private String clientToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
    }

    @Test
    @Tag("smoke")
    @Tag("regression")
    @Story("Create Application")
    @DisplayName("Create loan application successfully")
    void shouldCreateLoanApplication() {
        LoanApplicationRequest request = LoanRequestTemplates.approved();
        LoanApplicationResponse response = loanClient.createApplication(clientToken, request);
        LoanAssertions.assertApplicationCreated(response, request);
    }

    @Test
    @Tag("regression")
    @Story("Get Application")
    @DisplayName("Get application by ID")
    void shouldGetApplicationById() {
        LoanApplicationResponse created = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        LoanApplicationResponse fetched = loanClient.getApplication(clientToken, created.getId());
        assertEquals(created.getId(), fetched.getId());
    }

    @Test
    @Tag("regression")
    @Story("List Applications")
    @DisplayName("Get my applications")
    void shouldGetMyApplications() {
        loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        loanClient.getMyApplicationsRaw(clientToken)
                .then()
                .statusCode(200);
    }

    @Test
    @Tag("regression")
    @Story("Create Application")
    @DisplayName("Create multiple applications for same client")
    void shouldCreateMultipleApplications() {
        LoanApplicationResponse app1 = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        LoanApplicationResponse app2 = loanClient.createApplication(clientToken, LoanRequestTemplates.rejectedLowIncome());
        assertNotEquals(app1.getId(), app2.getId(), "Applications should have different IDs");
    }
}
