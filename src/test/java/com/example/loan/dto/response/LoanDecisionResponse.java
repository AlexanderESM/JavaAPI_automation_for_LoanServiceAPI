package com.example.loan.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoanDecisionResponse {
    private Long id;
    private Long applicationId;
    private String decisionType;
    private String reason;
    private String comment;
    private String decidedAt;
    private String decidedBy;
}
