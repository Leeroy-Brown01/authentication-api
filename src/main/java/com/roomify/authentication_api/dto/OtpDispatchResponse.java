package com.roomify.authentication_api.dto;

public record OtpDispatchResponse(
        String message,
        String otpDebugCode
) {
}
