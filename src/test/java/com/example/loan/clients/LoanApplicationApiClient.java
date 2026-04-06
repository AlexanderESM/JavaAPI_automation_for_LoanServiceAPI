package com.example.loan.clients;

import com.example.loan.base.BaseApiClient;
import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.dto.response.StatusUpdateResponse;
import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;

public class LoanApplicationApiClient extends BaseApiClient {

    private static final String APPLICATIONS_PATH = "/api/loan-applications";

    @Step("Create loan application")
    public Response createApplicationRaw(String token, LoanApplicationRequest request) {
        return authRequest(token)
                .body(request)
                .post(APPLICATIONS_PATH);
    }

    @Step("Create loan application (raw body)")
    public Response createApplicationRaw(String token, Object body) {
        return authRequest(token)
                .body(body)
                .post(APPLICATIONS_PATH);
    }

    @Step("Create loan application (raw string body)")
    public Response createApplicationRawString(String token, String body) {
        return authRequest(token)
                .body(body)
                .post(APPLICATIONS_PATH);
    }

    @Step("Create loan application")
    public LoanApplicationResponse createApplication(String token, LoanApplicationRequest request) {
        return withRetry(() -> extractAs(
                createApplicationRaw(token, request).then().statusCode(201).extract().response(),
                LoanApplicationResponse.class));
    }

    @Step("Get application by ID: {applicationId}")
    public Response getApplicationRaw(String token, Long applicationId) {
        return authRequest(token)
                .get(APPLICATIONS_PATH + "/" + applicationId);
    }

    @Step("Get application by ID: {applicationId}")
    public LoanApplicationResponse getApplication(String token, Long applicationId) {
        return withRetry(() -> extractAs(
                getApplicationRaw(token, applicationId).then().statusCode(200).extract().response(),
                LoanApplicationResponse.class));
    }

    @Step("Get my applications (page={page}, size={size})")
    public Response getMyApplicationsRaw(String token, int page, int size) {
        return authRequest(token)
                .queryParam("page", page)
                .queryParam("size", size)
                .get(APPLICATIONS_PATH + "/my");
    }

    @Step("Get my applications (page={page}, size={size}, sort={sort})")
    public Response getMyApplicationsRaw(String token, int page, int size, String sort) {
        return authRequest(token)
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("sort", sort)
                .get(APPLICATIONS_PATH + "/my");
    }

    @Step("Get my applications")
    public Response getMyApplicationsRaw(String token) {
        return authRequest(token)
                .get(APPLICATIONS_PATH + "/my");
    }

    @Step("Get latest decision for application: {applicationId}")
    public Response getDecisionRaw(String token, Long applicationId) {
        return authRequest(token)
                .get(APPLICATIONS_PATH + "/" + applicationId + "/decision");
    }

    @Step("Get latest decision for application: {applicationId}")
    public LoanDecisionResponse getDecision(String token, Long applicationId) {
        return withRetry(() -> extractAs(
                getDecisionRaw(token, applicationId).then().statusCode(200).extract().response(),
                LoanDecisionResponse.class));
    }

    @Step("Get decision history for application: {applicationId}")
    public Response getDecisionHistoryRaw(String token, Long applicationId) {
        return authRequest(token)
                .get(APPLICATIONS_PATH + "/" + applicationId + "/decisions");
    }

    @Step("Get decision history for application: {applicationId}")
    public List<LoanDecisionResponse> getDecisionHistory(String token, Long applicationId) {
        return withRetry(() -> List.of(
                getDecisionHistoryRaw(token, applicationId)
                        .then().statusCode(200).extract()
                        .as(LoanDecisionResponse[].class)));
    }

    @Step("Cancel application: {applicationId}")
    public Response cancelApplicationRaw(String token, Long applicationId) {
        return authRequest(token)
                .post(APPLICATIONS_PATH + "/" + applicationId + "/cancel");
    }

    @Step("Cancel application: {applicationId}")
    public StatusUpdateResponse cancelApplication(String token, Long applicationId) {
        return withRetry(() -> extractAs(
                cancelApplicationRaw(token, applicationId).then().statusCode(200).extract().response(),
                StatusUpdateResponse.class));
    }
}
