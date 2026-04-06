package com.example.loan.tests.pagination;

import com.example.loan.assertions.PageAssertions;
import com.example.loan.base.BaseTest;
import com.example.loan.data.LoanRequestTemplates;
import com.example.loan.steps.AuthSteps;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Epic("Loan Service API")
@Feature("Pagination")
@Owner("QA Team")
class PaginationTests extends BaseTest {

    private String clientToken;
    private String mgrToken;
    private final AuthSteps authSteps = new AuthSteps(authClient);

    @BeforeEach
    void setUp() {
        clientToken = authSteps.registerAndLoginClient().getToken();
        mgrToken = managerToken();

        loanClient.createApplication(clientToken, LoanRequestTemplates.approved());
        loanClient.createApplication(clientToken, LoanRequestTemplates.rejectedLowIncome());
        loanClient.createApplication(clientToken, LoanRequestTemplates.rejectedBadCredit());
    }

    @Test
    @Tag("regression")
    @Story("Client Pagination")
    @DisplayName("Get my applications with page and size")
    void shouldReturnPaginatedClientApplications() {
        Response response = loanClient.getMyApplicationsRaw(clientToken, 0, 2);

        PageAssertions.assertPageMetadata(response, 0, 2);
        PageAssertions.assertPageSizeRespected(response, 2);
        PageAssertions.assertTotalElementsAtLeast(response, 3);
    }

    @Test
    @Tag("regression")
    @Story("Client Pagination")
    @DisplayName("Get my applications page has content")
    void shouldReturnNonEmptyPage() {
        Response response = loanClient.getMyApplicationsRaw(clientToken, 0, 10);
        PageAssertions.assertPageHasContent(response);
    }

    @Test
    @Tag("regression")
    @Story("Client Pagination")
    @DisplayName("Get my applications with small page size returns correct count")
    void shouldRespectSmallPageSize() {
        Response response = loanClient.getMyApplicationsRaw(clientToken, 0, 1);

        PageAssertions.assertPageMetadata(response, 0, 1);
        PageAssertions.assertPageSizeRespected(response, 1);
    }

    @Test
    @Tag("regression")
    @Story("Client Pagination")
    @DisplayName("Get my applications far page returns empty")
    void shouldReturnEmptyForFarPage() {
        Response response = loanClient.getMyApplicationsRaw(clientToken, 999, 10);
        PageAssertions.assertPageEmpty(response);
    }

    @Test
    @Tag("regression")
    @Story("Manager Pagination")
    @DisplayName("Manager gets paginated applications")
    void shouldReturnPaginatedManagerApplications() {
        Response response = managerClient.getAllApplicationsRaw(mgrToken, 0, 5);

        PageAssertions.assertPageMetadata(response, 0, 5);
        PageAssertions.assertPageHasContent(response);
    }

    @Test
    @Tag("regression")
    @Story("Manager Pagination")
    @DisplayName("Manager pagination respects page size")
    void shouldRespectManagerPageSize() {
        Response response = managerClient.getAllApplicationsRaw(mgrToken, 0, 2);

        PageAssertions.assertPageSizeRespected(response, 2);
    }

    // --- Sorting ---

    @Test
    @Tag("regression")
    @Story("Client Sorting")
    @DisplayName("Get my applications sorted by createdAt descending")
    void shouldSortByCreatedAtDescending() {
        Response response = loanClient.getMyApplicationsRaw(clientToken, 0, 10, "createdAt,desc");

        PageAssertions.assertPageHasContent(response);
        PageAssertions.assertSortedDescending(response, "createdAt");
    }

    @Test
    @Tag("regression")
    @Story("Client Sorting")
    @DisplayName("Get my applications sorted by createdAt ascending")
    void shouldSortByCreatedAtAscending() {
        Response response = loanClient.getMyApplicationsRaw(clientToken, 0, 10, "createdAt,asc");

        PageAssertions.assertPageHasContent(response);
        PageAssertions.assertSortedAscending(response, "createdAt");
    }
}
