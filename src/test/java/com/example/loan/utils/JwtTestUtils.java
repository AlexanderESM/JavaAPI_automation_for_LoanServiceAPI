package com.example.loan.utils;

import java.util.Base64;

public final class JwtTestUtils {

    private JwtTestUtils() {
    }

    public static String generateExpiredToken(String username) {
        String header = base64Encode("{\"alg\":\"HS384\"}");
        long expiredEpoch = (System.currentTimeMillis() / 1000) - 3600; // 1 hour ago
        long iat = expiredEpoch - 86400; // issued 1 day before expiry
        String payload = base64Encode(
                "{\"sub\":\"" + username + "\","
                        + "\"role\":\"ROLE_CLIENT\","
                        + "\"iat\":" + iat + ","
                        + "\"exp\":" + expiredEpoch + "}");
        String fakeSignature = base64Encode("invalid_signature_for_testing_purposes_only_padding");
        return header + "." + payload + "." + fakeSignature;
    }

    private static String base64Encode(String input) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(input.getBytes());
    }
}
