package com.example.loan.listeners;

import io.qameta.allure.Allure;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class AllureRestAssuredFilter implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        Response response = ctx.next(requestSpec, responseSpec);

        String requestBody = requestSpec.getBody() != null ? requestSpec.getBody().toString() : "empty";
        Allure.addAttachment("Request: " + requestSpec.getMethod() + " " + requestSpec.getURI(),
                "application/json", requestBody);

        Allure.addAttachment("Response: " + response.getStatusCode(),
                "application/json", response.getBody().asPrettyString());

        return response;
    }
}
