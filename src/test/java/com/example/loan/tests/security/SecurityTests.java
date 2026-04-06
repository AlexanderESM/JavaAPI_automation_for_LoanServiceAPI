package com.example.loan.tests.security;

import com.example.loan.assertions.ErrorAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.dto.response.ErrorResponse;
import com.example.loan.utils.JwtTestUtils;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Epic("Loan Service API")
@Feature("Security")
@Owner("QA Team")
class SecurityTests extends BaseTest {

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("JWT Validation")
    @DisplayName("Expired JWT token returns 401 with Unauthorized error body")
    void shouldRejectExpiredToken() {
        String expiredToken = JwtTestUtils.generateExpiredToken("expired_test_user");

        Response response = loanClient.getMyApplicationsRaw(expiredToken);

        ErrorAssertions.assertStatusCode(response, 401);
        ErrorResponse error = ErrorAssertions.extractError(response);
        assertAll("Expired token error body",
                () -> assertEquals(401, error.getStatus(), "Error status should be 401"),
                () -> assertEquals("Unauthorized", error.getError(), "Error type should be Unauthorized"),
                () -> assertNotNull(error.getMessage(), "Error message should not be null")
        );
    }

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("JWT Validation")
    @DisplayName("Malformed JWT structure returns 401 with error body")
    void shouldRejectMalformedJwtStructure() {
        String malformedToken = "not.a.valid.jwt.at.all";

        Response response = loanClient.getMyApplicationsRaw(malformedToken);

        ErrorAssertions.assertStatusCode(response, 401);
        ErrorResponse error = ErrorAssertions.extractError(response);
        assertAll("Malformed JWT error body",
                () -> assertEquals(401, error.getStatus(), "Error status should be 401"),
                () -> assertEquals("Unauthorized", error.getError(), "Error type should be Unauthorized"),
                () -> assertNotNull(error.getMessage(), "Error message should not be null")
        );
    }

    @Test
    @Tag("security")
    @Tag("regression")
    @Story("JWT Validation")
    @DisplayName("Empty Authorization header returns 401")
    void shouldRejectEmptyAuthHeader() {
        Response response = loanClient.getMyApplicationsRaw("");

        ErrorAssertions.assertStatusCode(response, 401);
        ErrorResponse error = ErrorAssertions.extractError(response);
        assertEquals("Unauthorized", error.getError(), "Error type should be Unauthorized");
    }
}
