package com.roomify.authentication_api.dto;

import com.roomify.authentication_api.enums.UserRole;
import com.roomify.authentication_api.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "fullName is required")
        @Size(max = 120, message = "fullName must be at most 120 characters")
        String fullName,

        @NotBlank(message = "email is required")
        @Email(message = "email must be valid")
        String email,

        @NotBlank(message = "password is required")
        @StrongPassword
        String password,

        @Size(max = 25, message = "phoneNumber must be at most 25 characters")
        String phoneNumber,

        UserRole role
) {
}
