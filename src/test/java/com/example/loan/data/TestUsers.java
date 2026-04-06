package com.example.loan.data;

import com.example.loan.dto.request.LoginRequest;
import com.example.loan.dto.request.RegisterRequest;
import com.example.loan.utils.IdGenerator;

public final class TestUsers {

    private TestUsers() {
    }

    public static RegisterRequest newClient() {
        return RegisterRequest.builder()
                .username(IdGenerator.uniqueUsername("client"))
                .password("Test@12345")
                .build();
    }

    public static LoginRequest loginFor(RegisterRequest register) {
        return LoginRequest.builder()
                .username(register.getUsername())
                .password(register.getPassword())
                .build();
    }

    public static LoginRequest login(String username, String password) {
        return LoginRequest.builder()
                .username(username)
                .password(password)
                .build();
    }
}
