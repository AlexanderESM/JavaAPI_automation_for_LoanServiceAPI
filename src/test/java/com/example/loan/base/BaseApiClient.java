package com.example.loan.base;

import com.example.loan.config.RestAssuredConfig;
import com.example.loan.config.TestConfig;
import com.example.loan.utils.RetryUtils;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

import static io.restassured.RestAssured.given;

public abstract class BaseApiClient {

    private static final Logger log = LoggerFactory.getLogger(BaseApiClient.class);

    private static final java.util.function.Predicate<Exception> INFRA_ERROR = e ->
            e.getMessage() != null && (
                    e.getMessage().contains("Connection refused")
                            || e.getMessage().contains("Connection reset")
                            || e.getMessage().contains("Read timed out")
            );

    protected RequestSpecification baseRequest() {
        return given().spec(RestAssuredConfig.baseSpec());
    }

    protected RequestSpecification authRequest(String token) {
        return given().spec(RestAssuredConfig.authSpec(token));
    }

    protected <T> T extractAs(Response response, Class<T> clazz) {
        return response.then().extract().as(clazz);
    }

    protected <T> T withRetry(Supplier<T> action) {
        return RetryUtils.retry(
                TestConfig.config().retryMaxAttempts(),
                TestConfig.config().retryDelayMillis(),
                action,
                INFRA_ERROR
        );
    }
}
