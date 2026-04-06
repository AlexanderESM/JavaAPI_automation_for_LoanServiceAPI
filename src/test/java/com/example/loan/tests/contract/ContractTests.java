package com.example.loan.tests.contract;

import com.example.loan.assertions.ContractAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.data.TestUsers;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.steps.AuthSteps;
import com.example.loan.steps.ClientLoanSteps;
import com.example.loan.validation.OpenApiValidator;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Loan Service API")
@Feature("Contract Testing")
@Owner("QA Team")
class ContractTests extends BaseTest {

    private String clientToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);
    private final ClientLoanSteps clientSteps = new ClientLoanSteps(loanClient, waitUtils);

    @BeforeAll
    static void checkEnabled() {
        Assumptions.assumeTrue(OpenApiValidator.isEnabled(),
                "OpenAPI validation is disabled via config");
    }

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Auth Contract")
    @DisplayName("Register response matches OpenAPI schema")
    void shouldValidateRegisterResponseSchema() {
        Response response = authClient.registerRaw(TestUsers.newClient());
        response.then().statusCode(201);
        ContractAssertions.assertRegisterSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Auth Contract")
    @DisplayName("Login response matches OpenAPI schema")
    void shouldValidateLoginResponseSchema() {
        RegisterRequest req = TestUsers.newClient();
        authClient.register(req);
        Response response = authClient.loginRaw(TestUsers.loginFor(req));
        response.then().statusCode(200);
        ContractAssertions.assertLoginSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Loan Application Contract")
    @DisplayName("Create application response matches OpenAPI schema")
    void shouldValidateCreateApplicationSchema() {
        Response response = loanClient.createApplicationRaw(clientToken, LoanRequestTemplates.approved());
        response.then().statusCode(201);
        ContractAssertions.assertLoanApplicationSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Loan Application Contract")
    @DisplayName("Get application by ID response matches OpenAPI schema")
    void shouldValidateGetApplicationSchema() {
        LoanApplicationResponse created = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        Response response = loanClient.getApplicationRaw(clientToken, created.getId());
        response.then().statusCode(200);
        ContractAssertions.assertLoanApplicationSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Loan Application Contract")
    @DisplayName("Get my applications paginated response matches OpenAPI schema")
    void shouldValidatePaginatedSchema() {
        loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        Response response = loanClient.getMyApplicationsRaw(clientToken, 0, 10);
        response.then().statusCode(200);
        ContractAssertions.assertPageSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Loan Application Contract")
    @DisplayName("Get decision response matches OpenAPI schema")
    void shouldValidateDecisionSchema() {
        LoanApplicationResponse app = clientSteps.createApprovedApplication(clientToken);
        waitUtils.waitForDecision(app.getId(), clientToken);
        Response response = loanClient.getDecisionRaw(clientToken, app.getId());
        response.then().statusCode(200);
        ContractAssertions.assertDecisionSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Loan Application Contract")
    @DisplayName("Cancel application response matches OpenAPI schema")
    void shouldValidateCancelSchema() {
        LoanApplicationResponse app = loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        Response response = loanClient.cancelApplicationRaw(clientToken, app.getId());
        response.then().statusCode(200);
        ContractAssertions.assertStatusUpdateSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Error Contract")
    @DisplayName("Error response matches OpenAPI schema")
    void shouldValidateErrorResponseSchema() {
        Response response = loanClient.getApplicationRaw(clientToken, 999999L);
        response.then().statusCode(404);
        ContractAssertions.assertErrorSchema(response);
    }

    @Test
    @Tag("contract")
    @Tag("regression")
    @Story("Manager Contract")
    @DisplayName("Manager get all applications response matches OpenAPI schema")
    void shouldValidateManagerPaginatedSchema() {
        String mgrToken = managerToken();
        loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        Response response = managerClient.getAllApplicationsRaw(mgrToken, 0, 10);
        response.then().statusCode(200);
        ContractAssertions.assertPageSchema(response);
    }
}
