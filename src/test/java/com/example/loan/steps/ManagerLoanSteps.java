package com.example.loan.steps;

import com.example.loan.clients.ManagerApiClient;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.dto.response.LoanDecisionResponse;
import com.example.loan.dto.response.StatusUpdateResponse;
import io.qameta.allure.Step;

public class ManagerLoanSteps {

    private final ManagerApiClient managerClient;

    public ManagerLoanSteps(ManagerApiClient managerClient) {
        this.managerClient = managerClient;
    }

    @Step("Approve application {applicationId} as manager")
    public LoanDecisionResponse approveApplication(String managerToken, Long applicationId) {
        return managerClient.makeDecision(managerToken, applicationId, LoanRequestTemplates.approveDecision());
    }

    @Step("Reject application {applicationId} as manager")
    public LoanDecisionResponse rejectApplication(String managerToken, Long applicationId) {
        return managerClient.makeDecision(managerToken, applicationId, LoanRequestTemplates.rejectDecision());
    }

    @Step("Issue loan for application {applicationId}")
    public StatusUpdateResponse issueLoan(String managerToken, Long applicationId) {
        return managerClient.issueLoan(managerToken, applicationId);
    }
}
