package com.example.loan.assertions;

import com.example.loan.dto.response.LoginResponse;
import com.example.loan.dto.response.RegisterResponse;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.*;

public final class AuthAssertions {

    private AuthAssertions() {
    }

    public static void assertLoginSuccess(LoginResponse response) {
        assertAll("Login success",
                () -> assertNotNull(response.getToken(), "Token should not be null"),
                () -> assertFalse(response.getToken().isBlank(), "Token should not be blank")
        );
    }

    public static void assertRegistrationSuccess(RegisterResponse response, String expectedUsername) {
        assertAll("Registration success",
                () -> assertNotNull(response.getId(), "User ID should not be null"),
                () -> assertEquals(expectedUsername, response.getUsername(), "Username mismatch"),
                () -> assertNotNull(response.getRole(), "Role should not be null")
        );
    }

    public static void assertAuthFailure(Response response, int expectedStatus) {
        assertEquals(expectedStatus, response.getStatusCode(),
                "Expected auth failure status " + expectedStatus + " but got " + response.getStatusCode());
    }

    public static void assertUnauthorized(Response response) {
        assertAuthFailure(response, 401);
    }

    public static void assertForbidden(Response response) {
        assertAuthFailure(response, 403);
    }
}
