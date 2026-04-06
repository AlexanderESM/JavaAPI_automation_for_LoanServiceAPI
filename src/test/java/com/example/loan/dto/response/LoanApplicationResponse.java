package com.example.loan.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoanApplicationResponse {
    private Long id;
    private String applicantName;
    private Integer age;
    private Double monthlyIncome;
    private Double requestedAmount;
    private Integer termMonths;
    private String employmentStatus;
    private String creditHistoryStatus;
    private String status;
    private String createdAt;
    private String updatedAt;
    private String createdBy;
    private String issuedBy;
    private String issuedAt;
}
