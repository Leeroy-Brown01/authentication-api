package com.roomify.authentication_api.dto;

import com.roomify.authentication_api.enums.UserRole;
import java.util.UUID;

public record UserSummaryResponse(
        UUID userId,
        String email,
        String fullName,
        UserRole role,
        boolean emailVerified,
        boolean phoneVerified
) {
}
