package com.roomify.authentication_api.mapper;

import com.roomify.authentication_api.dto.AuthResponse;
import com.roomify.authentication_api.dto.UserSummaryResponse;
import com.roomify.authentication_api.model.AuthUser;
import org.springframework.stereotype.Component;

@Component
public class AuthMapper {

    public UserSummaryResponse toUserSummary(AuthUser user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole(),
                user.isEmailVerified(),
                user.isPhoneVerified()
        );
    }

    public AuthResponse toAuthResponse(
            AuthUser user,
            String accessToken,
            long accessTokenExpiresInSeconds,
            String refreshToken
    ) {
        return new AuthResponse("Bearer", accessToken, accessTokenExpiresInSeconds, refreshToken, toUserSummary(user));
    }
}
