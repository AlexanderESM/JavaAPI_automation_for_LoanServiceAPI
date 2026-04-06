package com.example.loan.assertions;

import com.example.loan.dto.response.ErrorResponse;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.*;

public final class ErrorAssertions {

    private ErrorAssertions() {
    }

    public static void assertNotFound(Response response) {
        assertStatusCode(response, 404);
    }

    public static void assertValidationError(Response response) {
        int status = response.getStatusCode();
        assertTrue(status == 400 || status == 422,
                "Expected validation error (400/422) but got " + status);
    }

    public static void assertStatusCode(Response response, int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode(),
                "Expected status " + expectedStatus + " but got " + response.getStatusCode()
                        + ". Body: " + response.getBody().asString());
    }

    public static ErrorResponse extractError(Response response) {
        return response.then().extract().as(ErrorResponse.class);
    }

    public static void assertErrorBody(Response response, int expectedStatus, String expectedPath) {
        ErrorResponse error = extractError(response);
        assertAll("Error response body",
                () -> assertEquals(expectedStatus, error.getStatus(), "Error status mismatch"),
                () -> assertNotNull(error.getMessage(), "Error message should not be null"),
                () -> assertEquals(expectedPath, error.getPath(), "Error path mismatch")
        );
    }

    public static void assertErrorMessageContains(Response response, String fragment) {
        ErrorResponse error = extractError(response);
        assertNotNull(error.getMessage(), "Error message should not be null");
        assertTrue(error.getMessage().toLowerCase().contains(fragment.toLowerCase()),
                "Expected error message to contain '" + fragment + "' but was: " + error.getMessage());
    }

    public static void assertNotFoundWithBody(Response response, String expectedPath) {
        assertNotFound(response);
        assertErrorBody(response, 404, expectedPath);
    }

    public static void assertValidationErrorWithBody(Response response) {
        assertValidationError(response);
        ErrorResponse error = extractError(response);
        assertAll("Validation error body",
                () -> assertNotNull(error.getStatus(), "Error status field should not be null"),
                () -> assertNotNull(error.getMessage(), "Validation error should have a message"),
                () -> assertNotNull(error.getPath(), "Validation error should have a path")
        );
    }

    public static void assertTransitionError(Response response) {
        int status = response.getStatusCode();
        assertTrue(status == 400 || status == 409 || status == 422,
                "Expected transition error (400/409/422) but got " + status);
        ErrorResponse error = extractError(response);
        assertNotNull(error.getMessage(),
                "Transition error should have a message explaining why the transition is invalid");
    }
}
