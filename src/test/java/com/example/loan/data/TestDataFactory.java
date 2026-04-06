package com.example.loan.data;

import java.util.Map;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static String malformedJsonBody() {
        return "{\"requestedAmount\": \"not_a_number\", \"termMonths\": \"abc\", broken}";
    }

    public static Map<String, Object> invalidEnumPayload() {
        return Map.of(
                "applicantName", "Test",
                "age", 30,
                "requestedAmount", 5000,
                "termMonths", 12,
                "monthlyIncome", 5000,
                "employmentStatus", "INVALID_STATUS",
                "creditHistoryStatus", "INVALID"
        );
    }
}
