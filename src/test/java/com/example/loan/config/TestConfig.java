package com.example.loan.config;

import org.aeonbits.owner.ConfigFactory;

public final class TestConfig {

    private static final EnvironmentConfig CONFIG = ConfigFactory.create(EnvironmentConfig.class, System.getProperties(), System.getenv());

    private TestConfig() {
    }

    public static EnvironmentConfig config() {
        return CONFIG;
    }
}
