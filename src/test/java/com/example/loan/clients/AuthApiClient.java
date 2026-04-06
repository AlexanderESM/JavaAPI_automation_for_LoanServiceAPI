package com.example.loan.clients;

import com.example.loan.base.BaseApiClient;
import com.example.loan.dto.request.LoginRequest;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.dto.response.LoginResponse;
import com.example.loan.dto.response.RegisterResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class AuthApiClient extends BaseApiClient {

    private static final String REGISTER_PATH = "/api/auth/register";
    private static final String LOGIN_PATH = "/api/auth/login";

    @Step("Register user: {request.username}")
    public Response registerRaw(RegisterRequest request) {
        return baseRequest()
                .body(request)
                .post(REGISTER_PATH);
    }

    @Step("Register user: {request.username}")
    public RegisterResponse register(RegisterRequest request) {
        return withRetry(() -> extractAs(
                registerRaw(request).then().statusCode(201).extract().response(),
                RegisterResponse.class));
    }

    @Step("Login user: {request.username}")
    public Response loginRaw(LoginRequest request) {
        return baseRequest()
                .body(request)
                .post(LOGIN_PATH);
    }

    @Step("Login user: {request.username}")
    public LoginResponse login(LoginRequest request) {
        return withRetry(() -> extractAs(
                loginRaw(request).then().statusCode(200).extract().response(),
                LoginResponse.class));
    }
}
