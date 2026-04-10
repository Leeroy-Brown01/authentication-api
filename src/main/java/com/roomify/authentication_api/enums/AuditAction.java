package com.roomify.authentication_api.enums;

public enum AuditAction {
    REGISTER,
    LOGIN,
    LOGOUT,
    TOKEN_REFRESH,
    PASSWORD_RESET_REQUESTED,
    PASSWORD_RESET_COMPLETED,
    EMAIL_VERIFICATION_SENT,
    EMAIL_VERIFIED,
    OTP_SENT,
    OTP_VERIFIED,
    FRONTEND_ACTIVITY
}
