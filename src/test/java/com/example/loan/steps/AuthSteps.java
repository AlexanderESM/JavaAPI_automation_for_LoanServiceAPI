package com.example.loan.steps;

import com.example.loan.clients.AuthApiClient;
import com.example.loan.data.TestUsers;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.dto.response.LoginResponse;
import io.qameta.allure.Step;

public class AuthSteps {

    private final AuthApiClient authClient;

    public AuthSteps(AuthApiClient authClient) {
        this.authClient = authClient;
    }

    @Step("Register and login as new client")
    public LoginResponse registerAndLoginClient() {
        RegisterRequest request = TestUsers.newClient();
        authClient.register(request);
        return authClient.login(TestUsers.loginFor(request));
    }
}
