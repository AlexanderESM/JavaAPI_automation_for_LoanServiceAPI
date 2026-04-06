package com.example.loan.data;

import com.example.loan.dto.request.LoanApplicationRequest;
import com.example.loan.dto.request.ManagerDecisionRequest;

public final class LoanRequestTemplates {

    private LoanRequestTemplates() {
    }

    // --- Likely approved: good income, employed, good credit ---

    public static LoanApplicationRequest approved() {
        return LoanApplicationRequest.builder()
                .applicantName("John Doe")
                .age(35)
                .monthlyIncome(50000.0)
                .requestedAmount(5000.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    // --- Likely rejected: low income ---

    public static LoanApplicationRequest rejectedLowIncome() {
        return LoanApplicationRequest.builder()
                .applicantName("Low Income User")
                .age(30)
                .monthlyIncome(1000.0)
                .requestedAmount(5000.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    // --- Likely rejected: unemployed ---

    public static LoanApplicationRequest rejectedUnemployed() {
        return LoanApplicationRequest.builder()
                .applicantName("Unemployed User")
                .age(28)
                .monthlyIncome(500.0)
                .requestedAmount(5000.0)
                .termMonths(24)
                .employmentStatus("UNEMPLOYED")
                .creditHistoryStatus("NONE")
                .build();
    }

    // --- Likely rejected: bad credit ---

    public static LoanApplicationRequest rejectedBadCredit() {
        return LoanApplicationRequest.builder()
                .applicantName("Bad Credit User")
                .age(40)
                .monthlyIncome(1000.0)
                .requestedAmount(10000.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("BAD")
                .build();
    }

    // --- Borderline / manual review scenario ---

    public static LoanApplicationRequest manualReview() {
        return LoanApplicationRequest.builder()
                .applicantName("Borderline User")
                .age(30)
                .monthlyIncome(30000.0)
                .requestedAmount(100000.0)
                .termMonths(6)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    // --- Invalid payloads ---

    public static LoanApplicationRequest missingRequiredFields() {
        return LoanApplicationRequest.builder()
                .applicantName("Incomplete")
                .build();
    }

    public static LoanApplicationRequest negativeAmount() {
        return LoanApplicationRequest.builder()
                .applicantName("Negative Amount")
                .age(30)
                .monthlyIncome(5000.0)
                .requestedAmount(-1000.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    public static LoanApplicationRequest invalidAge() {
        return LoanApplicationRequest.builder()
                .applicantName("Invalid Age")
                .age(200)
                .monthlyIncome(5000.0)
                .requestedAmount(5000.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    public static LoanApplicationRequest tooSmallAmount() {
        return LoanApplicationRequest.builder()
                .applicantName("Small Amount")
                .age(30)
                .monthlyIncome(5000.0)
                .requestedAmount(100.0)
                .termMonths(12)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    public static LoanApplicationRequest termTooShort() {
        return LoanApplicationRequest.builder()
                .applicantName("Short Term")
                .age(30)
                .monthlyIncome(5000.0)
                .requestedAmount(5000.0)
                .termMonths(1)
                .employmentStatus("EMPLOYED")
                .creditHistoryStatus("GOOD")
                .build();
    }

    // --- Manager decisions ---

    public static ManagerDecisionRequest approveDecision() {
        return ManagerDecisionRequest.builder()
                .decisionType("APPROVE")
                .reason("PASSED_SCORING")
                .comment("Approved by manager")
                .build();
    }

    public static ManagerDecisionRequest rejectDecision() {
        return ManagerDecisionRequest.builder()
                .decisionType("REJECT")
                .reason("HIGH_DEBT_LOAD")
                .comment("Rejected by manager")
                .build();
    }
}
