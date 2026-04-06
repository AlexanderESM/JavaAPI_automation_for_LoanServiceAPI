package com.example.loan.config;

import org.aeonbits.owner.Config;
import org.aeonbits.owner.Config.Sources;

@Sources({
        "system:properties",
        "system:env",
        "classpath:env-${env}.properties",
        "classpath:env-local.properties"
})
public interface EnvironmentConfig extends Config {

    @Key("base.url")
    @DefaultValue("http://localhost:8080")
    String baseUrl();

    @Key("client.username")
    @DefaultValue("testclient")
    String clientUsername();

    @Key("client.password")
    @DefaultValue("password123")
    String clientPassword();

    @Key("manager.username")
    @DefaultValue("manager")
    String managerUsername();

    @Key("manager.password")
    @DefaultValue("manager123")
    String managerPassword();

    @Key("async.timeout.seconds")
    @DefaultValue("30")
    int asyncTimeoutSeconds();

    @Key("async.poll.interval.millis")
    @DefaultValue("500")
    int asyncPollIntervalMillis();

    @Key("openapi.validation.enabled")
    @DefaultValue("true")
    boolean openApiValidationEnabled();

    @Key("retry.max.attempts")
    @DefaultValue("3")
    int retryMaxAttempts();

    @Key("retry.delay.millis")
    @DefaultValue("1000")
    long retryDelayMillis();
}
