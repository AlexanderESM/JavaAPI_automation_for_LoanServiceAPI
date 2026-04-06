package com.example.loan.assertions;

import io.restassured.response.Response;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public final class PageAssertions {

    private PageAssertions() {
    }

    public static void assertPageHasContent(Response response) {
        response.then().statusCode(200);
        assertFalse(response.jsonPath().getList("content").isEmpty(),
                "Page content should not be empty");
    }

    public static void assertPageMetadata(Response response, int expectedPage, int expectedSize) {
        response.then().statusCode(200);
        assertAll("Page metadata",
                () -> assertEquals(expectedPage, response.jsonPath().getInt("number"), "Page number mismatch"),
                () -> assertEquals(expectedSize, response.jsonPath().getInt("size"), "Page size mismatch"),
                () -> assertNotNull(response.jsonPath().get("totalElements"), "totalElements should be present"),
                () -> assertNotNull(response.jsonPath().get("totalPages"), "totalPages should be present")
        );
    }

    public static void assertPageEmpty(Response response) {
        response.then().statusCode(200);
        assertTrue(response.jsonPath().getBoolean("empty"),
                "Page should be empty");
    }

    public static void assertPageSizeRespected(Response response, int requestedSize) {
        response.then().statusCode(200);
        int numberOfElements = response.jsonPath().getInt("numberOfElements");
        assertTrue(numberOfElements <= requestedSize,
                "Number of elements (" + numberOfElements + ") should not exceed requested size (" + requestedSize + ")");
    }

    public static void assertTotalElementsAtLeast(Response response, int minElements) {
        response.then().statusCode(200);
        long total = response.jsonPath().getLong("totalElements");
        assertTrue(total >= minElements,
                "Expected at least " + minElements + " total elements but got " + total);
    }

    public static void assertAllContentHasStatus(Response response, String expectedStatus) {
        response.then().statusCode(200);
        List<String> statuses = response.jsonPath().getList("content.status", String.class);
        assertFalse(statuses.isEmpty(),
                "Page content should not be empty for status filter validation");
        assertTrue(statuses.stream().allMatch(expectedStatus::equals),
                "All items should have status '" + expectedStatus + "' but found: " + statuses);
    }

    public static void assertSortedDescending(Response response, String field) {
        response.then().statusCode(200);
        List<String> values = response.jsonPath().getList("content." + field, String.class);
        assertFalse(values.isEmpty(), "Page content should not be empty for sort validation");
        for (int i = 0; i < values.size() - 1; i++) {
            assertTrue(values.get(i).compareTo(values.get(i + 1)) >= 0,
                    "Expected descending order by " + field + " but found: " + values);
        }
    }

    public static void assertSortedAscending(Response response, String field) {
        response.then().statusCode(200);
        List<String> values = response.jsonPath().getList("content." + field, String.class);
        assertFalse(values.isEmpty(), "Page content should not be empty for sort validation");
        for (int i = 0; i < values.size() - 1; i++) {
            assertTrue(values.get(i).compareTo(values.get(i + 1)) <= 0,
                    "Expected ascending order by " + field + " but found: " + values);
        }
    }
}
