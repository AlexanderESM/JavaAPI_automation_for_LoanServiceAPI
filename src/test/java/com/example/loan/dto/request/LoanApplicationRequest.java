package com.example.loan.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoanApplicationRequest {
    private String applicantName;
    private Integer age;
    private Double monthlyIncome;
    private Double requestedAmount;
    private Integer termMonths;
    private String employmentStatus;
    private String creditHistoryStatus;
}
