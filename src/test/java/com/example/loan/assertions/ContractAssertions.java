package com.example.loan.assertions;

import com.example.loan.validation.OpenApiValidator;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public final class ContractAssertions {

    private ContractAssertions() {
    }

    @Step("Validate loan application response schema")
    public static void assertLoanApplicationSchema(Response response) {
        OpenApiValidator.assertLoanApplicationSchema(response);
    }

    @Step("Validate loan decision response schema")
    public static void assertDecisionSchema(Response response) {
        OpenApiValidator.assertDecisionSchema(response);
    }

    @Step("Validate status update response schema")
    public static void assertStatusUpdateSchema(Response response) {
        OpenApiValidator.assertStatusUpdateSchema(response);
    }

    @Step("Validate user registration response schema")
    public static void assertRegisterSchema(Response response) {
        OpenApiValidator.assertUserResponseSchema(response);
    }

    @Step("Validate login response schema")
    public static void assertLoginSchema(Response response) {
        OpenApiValidator.assertLoginResponseSchema(response);
    }

    @Step("Validate error response schema")
    public static void assertErrorSchema(Response response) {
        OpenApiValidator.assertErrorResponseSchema(response);
    }

    @Step("Validate paginated response schema")
    public static void assertPageSchema(Response response) {
        OpenApiValidator.assertPageResponseSchema(response);
    }
}
