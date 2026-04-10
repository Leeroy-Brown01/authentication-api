package com.roomify.authentication_api.dto;

import com.roomify.authentication_api.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank(message = "token is required")
        String token,

        @NotBlank(message = "newPassword is required")
        @StrongPassword
        String newPassword
) {
}
