package com.roomify.authentication_api.dto;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long accessTokenExpiresInSeconds,
        String refreshToken,
        UserSummaryResponse user
) {
}
