package com.example.loan.tests.auth;

import com.example.loan.assertions.AuthAssertions;
import com.example.loan.assertions.ErrorAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.config.TestConfig;
import com.example.loan.data.TestUsers;
import com.example.loan.dto.request.LoginRequest;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.dto.response.LoginResponse;
import com.example.loan.dto.response.RegisterResponse;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("Loan Service API")
@Feature("Authentication")
@Owner("QA Team")
class AuthTests extends BaseTest {

    @Test
    @Tag("smoke")
    @Tag("auth")
    @Story("User Registration")
    @DisplayName("Register new client successfully")
    void shouldRegisterNewClient() {
        RegisterRequest request = TestUsers.newClient();
        RegisterResponse response = authClient.register(request);
        AuthAssertions.assertRegistrationSuccess(response, request.getUsername());
    }

    @Test
    @Tag("smoke")
    @Tag("auth")
    @Story("User Login")
    @DisplayName("Login with valid credentials")
    void shouldLoginWithValidCredentials() {
        RegisterRequest registerReq = TestUsers.newClient();
        authClient.register(registerReq);

        LoginResponse response = authClient.login(TestUsers.loginFor(registerReq));
        AuthAssertions.assertLoginSuccess(response);
    }

    @Test
    @Tag("auth")
    @Tag("security")
    @Story("User Login")
    @DisplayName("Login with wrong password returns 401")
    void shouldFailLoginWithWrongPassword() {
        RegisterRequest registerReq = TestUsers.newClient();
        authClient.register(registerReq);

        Response response = authClient.loginRaw(LoginRequest.builder()
                .username(registerReq.getUsername())
                .password("wrong_password")
                .build());

        AuthAssertions.assertUnauthorized(response);
    }

    @Test
    @Tag("auth")
    @Tag("security")
    @Story("User Login")
    @DisplayName("Login with non-existent user returns 401")
    void shouldFailLoginWithNonExistentUser() {
        Response response = authClient.loginRaw(LoginRequest.builder()
                .username("nonexistent_user_" + System.currentTimeMillis())
                .password("password")
                .build());

        AuthAssertions.assertUnauthorized(response);
    }

    @Test
    @Tag("auth")
    @Tag("regression")
    @Story("User Registration")
    @DisplayName("Register duplicate username returns conflict")
    void shouldFailRegisterDuplicateUsername() {
        RegisterRequest request = TestUsers.newClient();
        authClient.register(request);

        Response response = authClient.registerRaw(request);
        int status = response.getStatusCode();
        assertTrue(status == 409 || status == 400,
                "Expected 409 or 400 for duplicate registration but got " + status);
    }

    @Test
    @Tag("auth")
    @Tag("regression")
    @Story("User Login")
    @DisplayName("Login as pre-existing manager")
    void shouldLoginAsManager() {
        LoginResponse response = authClient.login(
                TestUsers.login(
                        TestConfig.config().managerUsername(),
                        TestConfig.config().managerPassword()));
        AuthAssertions.assertLoginSuccess(response);
    }

    @Test
    @Tag("negative")
    @Tag("auth")
    @Story("Registration Validation")
    @DisplayName("Register with too short username returns 400")
    void shouldRejectShortUsername() {
        Response response = authClient.registerRaw(RegisterRequest.builder()
                .username("ab")
                .password("ValidPass123")
                .build());
        ErrorAssertions.assertValidationError(response);
    }

    @Test
    @Tag("negative")
    @Tag("auth")
    @Story("Registration Validation")
    @DisplayName("Register with too short password returns 400")
    void shouldRejectShortPassword() {
        Response response = authClient.registerRaw(RegisterRequest.builder()
                .username("validusername")
                .password("12345")
                .build());
        ErrorAssertions.assertValidationError(response);
    }

    @Test
    @Tag("negative")
    @Tag("auth")
    @Story("Registration Validation")
    @DisplayName("Register with missing username returns 400")
    void shouldRejectMissingUsername() {
        Response response = authClient.registerRaw(RegisterRequest.builder()
                .password("ValidPass123")
                .build());
        ErrorAssertions.assertValidationError(response);
    }

    @Test
    @Tag("negative")
    @Tag("auth")
    @Story("Registration Validation")
    @DisplayName("Register with missing password returns 400")
    void shouldRejectMissingPassword() {
        Response response = authClient.registerRaw(RegisterRequest.builder()
                .username("validusername")
                .build());
        ErrorAssertions.assertValidationError(response);
    }
}
