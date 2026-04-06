package com.example.loan.clients;

import com.example.loan.base.BaseApiClient;
import com.example.loan.dto.request.ManagerDecisionRequest;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.dto.response.StatusUpdateResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class ManagerApiClient extends BaseApiClient {

    private static final String MANAGER_PATH = "/api/manager/loan-applications";

    @Step("Get all applications as manager")
    public Response getAllApplicationsRaw(String token) {
        return authRequest(token)
                .get(MANAGER_PATH);
    }

    @Step("Get all applications as manager (page={page}, size={size})")
    public Response getAllApplicationsRaw(String token, int page, int size) {
        return authRequest(token)
                .queryParam("page", page)
                .queryParam("size", size)
                .get(MANAGER_PATH);
    }

    @Step("Get applications as manager filtered by status: {status}")
    public Response getApplicationsByStatusRaw(String token, String status, int page, int size) {
        return authRequest(token)
                .queryParam("status", status)
                .queryParam("page", page)
                .queryParam("size", size)
                .get(MANAGER_PATH);
    }

    @Step("Make decision on application {applicationId}")
    public Response makeDecisionRaw(String token, Long applicationId, ManagerDecisionRequest request) {
        return authRequest(token)
                .body(request)
                .post(MANAGER_PATH + "/" + applicationId + "/decision");
    }

    @Step("Make decision on application {applicationId}")
    public LoanDecisionResponse makeDecision(String token, Long applicationId, ManagerDecisionRequest request) {
        return withRetry(() -> extractAs(
                makeDecisionRaw(token, applicationId, request).then().statusCode(200).extract().response(),
                LoanDecisionResponse.class));
    }

    @Step("Issue loan for application {applicationId}")
    public Response issueLoanRaw(String token, Long applicationId) {
        return authRequest(token)
                .post(MANAGER_PATH + "/" + applicationId + "/issue");
    }

    @Step("Issue loan for application {applicationId}")
    public StatusUpdateResponse issueLoan(String token, Long applicationId) {
        return withRetry(() -> extractAs(
                issueLoanRaw(token, applicationId).then().statusCode(200).extract().response(),
                StatusUpdateResponse.class));
    }
}
