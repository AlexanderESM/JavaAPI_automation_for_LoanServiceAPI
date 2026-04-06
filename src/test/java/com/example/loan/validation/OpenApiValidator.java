package com.example.loan.validation;

import com.example.loan.config.TestConfig;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;

public final class OpenApiValidator {

    private static final Logger log = LoggerFactory.getLogger(OpenApiValidator.class);

    private OpenApiValidator() {
    }

    public static boolean isEnabled() {
        return TestConfig.config().openApiValidationEnabled();
    }

    @Step("Validate response against schema: {schemaPath}")
    public static void assertMatchesSchema(Response response, String schemaPath) {
        if (!isEnabled()) {
            log.debug("Schema validation disabled, skipping");
            return;
        }

        try {
            String body = response.getBody().asString();
            assertThat("Response body should match schema " + schemaPath,
                    body, matchesJsonSchemaInClasspath(schemaPath));
            log.debug("Schema validation passed for {}", schemaPath);
        } catch (AssertionError e) {
            Allure.addAttachment("Schema Validation Error: " + schemaPath,
                    "text/plain", e.getMessage());
            throw e;
        }
    }

    public static void assertLoanApplicationSchema(Response response) {
        assertMatchesSchema(response, "schemas/loan-application-response.json");
    }

    public static void assertDecisionSchema(Response response) {
        assertMatchesSchema(response, "schemas/loan-decision-response.json");
    }

    public static void assertStatusUpdateSchema(Response response) {
        assertMatchesSchema(response, "schemas/status-update-response.json");
    }

    public static void assertUserResponseSchema(Response response) {
        assertMatchesSchema(response, "schemas/user-response.json");
    }

    public static void assertLoginResponseSchema(Response response) {
        assertMatchesSchema(response, "schemas/login-response.json");
    }

    public static void assertErrorResponseSchema(Response response) {
        assertMatchesSchema(response, "schemas/error-response.json");
    }

    public static void assertPageResponseSchema(Response response) {
        assertMatchesSchema(response, "schemas/page-response.json");
    }
}
