package com.example.loan.utils;

import java.util.concurrent.atomic.AtomicLong;

public final class IdGenerator {

    private static final AtomicLong COUNTER = new AtomicLong(System.currentTimeMillis());

    private IdGenerator() {
    }

    public static String uniqueUsername(String prefix) {
        return prefix + "_" + COUNTER.incrementAndGet();
    }
}
