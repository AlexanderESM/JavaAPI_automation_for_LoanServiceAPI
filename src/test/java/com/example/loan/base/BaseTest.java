package com.example.loan.base;

import com.example.loan.clients.AuthApiClient;
import com.example.loan.clients.LoanApplicationApiClient;
import com.example.loan.clients.ManagerApiClient;
import com.example.loan.config.TestConfig;
import com.example.loan.utils.TokenProvider;
import com.example.loan.utils.WaitUtils;
import org.junit.jupiter.api.BeforeAll;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class BaseTest {

    protected static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    protected static final AuthApiClient authClient = new AuthApiClient();
    protected static final LoanApplicationApiClient loanClient = new LoanApplicationApiClient();
    protected static final ManagerApiClient managerClient = new ManagerApiClient();
    protected static final TokenProvider tokenProvider = new TokenProvider(authClient);
    protected static final WaitUtils waitUtils = new WaitUtils(loanClient);

    @BeforeAll
    static void baseSetup() {
        log.info("Test environment: {}", System.getProperty("env", "local"));
        log.info("Base URL: {}", TestConfig.config().baseUrl());
    }

    protected String managerToken() {
        return tokenProvider.getToken(
                TestConfig.config().managerUsername(),
                TestConfig.config().managerPassword());
    }
}
