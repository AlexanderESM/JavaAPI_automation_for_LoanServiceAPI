package com.example.loan.steps;

import com.example.loan.clients.LoanApplicationApiClient;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.dto.response.LoanApplicationResponse;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.utils.WaitUtils;
import io.qameta.allure.Step;

public class ClientLoanSteps {

    private final LoanApplicationApiClient loanClient;
    private final WaitUtils waitUtils;

    public ClientLoanSteps(LoanApplicationApiClient loanClient, WaitUtils waitUtils) {
        this.loanClient = loanClient;
        this.waitUtils = waitUtils;
    }

    @Step("Create approved loan application and wait for processing")
    public LoanApplicationResponse createApprovedApplication(String token) {
        LoanApplicationResponse app = loanClient.createApplication(token, LoanRequestTemplates.approved());
        return waitUtils.waitForFinalStatus(app.getId(), token);
    }

    @Step("Create application for manual review and wait for processing")
    public LoanApplicationResponse createManualReviewApplication(String token) {
        LoanApplicationResponse app = loanClient.createApplication(token, LoanRequestTemplates.manualReview());
        return waitUtils.waitForFinalStatus(app.getId(), token);
    }

    @Step("Create application and wait for final status")
    public LoanApplicationResponse createAndWait(String token, LoanApplicationRequest request) {
        LoanApplicationResponse app = loanClient.createApplication(token, request);
        return waitUtils.waitForFinalStatus(app.getId(), token);
    }

    @Step("Create application and wait for decision")
    public LoanDecisionResponse createAndWaitForDecision(String token, LoanApplicationRequest request) {
        LoanApplicationResponse app = loanClient.createApplication(token, request);
        waitUtils.waitForFinalStatus(app.getId(), token);
        return waitUtils.waitForDecision(app.getId(), token);
    }
}
