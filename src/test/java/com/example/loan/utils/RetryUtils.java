package com.example.loan.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Predicate;
import java.util.function.Supplier;

public final class RetryUtils {

    private static final Logger log = LoggerFactory.getLogger(RetryUtils.class);

    private RetryUtils() {
    }

    public static <T> T retry(int maxAttempts, long delayMillis, Supplier<T> action,
                               Predicate<Exception> retryOn) {
        Exception lastException = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return action.get();
            } catch (Exception e) {
                lastException = e;
                if (!retryOn.test(e) || attempt == maxAttempts) {
                    break;
                }
                log.warn("Retry attempt {}/{} due to: {}", attempt, maxAttempts, e.getMessage());
                sleep(delayMillis);
            }
        }
        throw new RuntimeException("All " + maxAttempts + " attempts failed", lastException);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Retry interrupted", e);
        }
    }
}
