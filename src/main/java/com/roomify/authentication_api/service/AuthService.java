package com.roomify.authentication_api.service;

import com.roomify.authentication_api.config.AppAuthProperties;
import com.roomify.authentication_api.dto.ApiMessageResponse;
import com.roomify.authentication_api.dto.AuthResponse;
import com.roomify.authentication_api.dto.ForgotPasswordRequest;
import com.roomify.authentication_api.dto.LoginRequest;
import com.roomify.authentication_api.dto.LogoutRequest;
import com.roomify.authentication_api.dto.OtpDispatchResponse;
import com.roomify.authentication_api.dto.RefreshTokenRequest;
import com.roomify.authentication_api.dto.RegisterRequest;
import com.roomify.authentication_api.dto.ResetPasswordRequest;
import com.roomify.authentication_api.dto.SendEmailVerificationRequest;
import com.roomify.authentication_api.dto.SendOtpRequest;
import com.roomify.authentication_api.dto.UserSummaryResponse;
import com.roomify.authentication_api.dto.VerifyEmailRequest;
import com.roomify.authentication_api.dto.VerifyOtpRequest;
import com.roomify.authentication_api.enums.AuditAction;
import com.roomify.authentication_api.enums.UserRole;
import com.roomify.authentication_api.event.AuthEvent;
import com.roomify.authentication_api.event.AuthEventType;
import com.roomify.authentication_api.exception.BadRequestException;
import com.roomify.authentication_api.exception.InvalidCredentialsException;
import com.roomify.authentication_api.kafka.AuthEventPublisher;
import com.roomify.authentication_api.mapper.AuthMapper;
import com.roomify.authentication_api.model.AuthUser;
import com.roomify.authentication_api.security.SecurityUserPrincipal;
import com.roomify.authentication_api.security.JwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final VerificationService verificationService;
    private final AuditService auditService;
    private final AuthEventPublisher authEventPublisher;
    private final AuthMapper authMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;
    private final AppAuthProperties appAuthProperties;
    private final Clock clock;

    public AuthService(
            UserService userService,
            RefreshTokenService refreshTokenService,
            VerificationService verificationService,
            AuditService auditService,
            AuthEventPublisher authEventPublisher,
            AuthMapper authMapper,
            JwtTokenProvider jwtTokenProvider,
            AuthenticationManager authenticationManager,
            AppAuthProperties appAuthProperties,
            Clock clock
    ) {
        this.userService = userService;
        this.refreshTokenService = refreshTokenService;
        this.verificationService = verificationService;
        this.auditService = auditService;
        this.authEventPublisher = authEventPublisher;
        this.authMapper = authMapper;
        this.jwtTokenProvider = jwtTokenProvider;
        this.authenticationManager = authenticationManager;
        this.appAuthProperties = appAuthProperties;
        this.clock = clock;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, UserRole forcedRole, HttpServletRequest httpRequest) {
        UserRole role = forcedRole == null ? request.role() : forcedRole;
        if (role == null) {
            throw new BadRequestException("role is required for /api/auth/register");
        }

        AuthUser user = userService.registerUser(request, role);
        String accessToken = jwtTokenProvider.createAccessToken(user);
        String refreshToken = refreshTokenService.issueForUser(user);

        auditService.log(AuditAction.REGISTER, user.getId(), true, "User registered with role " + role.name(), httpRequest);
        publishEvent(AuthEventType.USER_REGISTERED, user, Map.of("role", role.name()));

        return authMapper.toAuthResponse(user, accessToken, jwtTokenProvider.getAccessTokenTtlSeconds(), refreshToken);
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (AuthenticationException ex) {
            auditService.log(AuditAction.LOGIN, null, false, "Failed login for email " + request.email(), httpRequest);
            throw new InvalidCredentialsException("Invalid email or password");
        }

        AuthUser user = userService.findByEmailOptional(request.email())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!user.isActive()) {
            throw new InvalidCredentialsException("User account is disabled");
        }

        String accessToken = jwtTokenProvider.createAccessToken(user);
        String refreshToken = refreshTokenService.issueForUser(user);
        auditService.log(AuditAction.LOGIN, user.getId(), true, "User logged in", httpRequest);
        publishEvent(AuthEventType.USER_LOGGED_IN, user, Map.of());

        return authMapper.toAuthResponse(user, accessToken, jwtTokenProvider.getAccessTokenTtlSeconds(), refreshToken);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request, HttpServletRequest httpRequest) {
        AuthUser user = refreshTokenService.validateAndGetUser(request.refreshToken());
        String rotatedRefreshToken = refreshTokenService.rotate(request.refreshToken());
        String accessToken = jwtTokenProvider.createAccessToken(user);

        auditService.log(AuditAction.TOKEN_REFRESH, user.getId(), true, "Refresh token rotated", httpRequest);

        return authMapper.toAuthResponse(
                user,
                accessToken,
                jwtTokenProvider.getAccessTokenTtlSeconds(),
                rotatedRefreshToken
        );
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse me(SecurityUserPrincipal principal) {
        AuthUser user = userService.findById(principal.getUserId());
        return authMapper.toUserSummary(user);
    }

    @Transactional
    public ApiMessageResponse logout(
            LogoutRequest request,
            SecurityUserPrincipal principal,
            HttpServletRequest httpRequest
    ) {
        if (request != null && StringUtils.hasText(request.refreshToken())) {
            refreshTokenService.revoke(request.refreshToken());
        }

        if (principal != null) {
            auditService.log(AuditAction.LOGOUT, principal.getUserId(), true, "User logged out", httpRequest);
            AuthUser user = userService.findById(principal.getUserId());
            publishEvent(AuthEventType.USER_LOGGED_OUT, user, Map.of());
        } else {
            auditService.log(AuditAction.LOGOUT, null, true, "Anonymous logout call", httpRequest);
        }

        return new ApiMessageResponse("Logout successful");
    }

    @Transactional
    public ApiMessageResponse forgotPassword(ForgotPasswordRequest request, HttpServletRequest httpRequest) {
        Optional<AuthUser> userOptional = userService.findByEmailOptional(request.email());
        userOptional.ifPresent(user -> {
            verificationService.issuePasswordResetToken(user);
            publishEvent(AuthEventType.PASSWORD_RESET_REQUESTED, user, Map.of());
            auditService.log(AuditAction.PASSWORD_RESET_REQUESTED, user.getId(), true, "Password reset requested", httpRequest);
        });

        if (userOptional.isEmpty()) {
            auditService.log(AuditAction.PASSWORD_RESET_REQUESTED, null, true, "Password reset requested for non-existing account", httpRequest);
        }

        return new ApiMessageResponse("If the account exists, password reset instructions were sent");
    }

    @Transactional
    public ApiMessageResponse resetPassword(ResetPasswordRequest request, HttpServletRequest httpRequest) {
        AuthUser user = verificationService.consumePasswordResetToken(request.token());
        userService.updatePassword(user, request.newPassword());
        refreshTokenService.revokeAllForUser(user);

        auditService.log(AuditAction.PASSWORD_RESET_COMPLETED, user.getId(), true, "Password reset completed", httpRequest);
        publishEvent(AuthEventType.PASSWORD_RESET_COMPLETED, user, Map.of());

        return new ApiMessageResponse("Password has been reset successfully");
    }

    @Transactional
    public ApiMessageResponse sendEmailVerification(SendEmailVerificationRequest request, HttpServletRequest httpRequest) {
        Optional<AuthUser> userOptional = userService.findByEmailOptional(request.email());
        userOptional.ifPresent(user -> {
            if (!user.isEmailVerified()) {
                verificationService.issueEmailVerificationToken(user);
                publishEvent(AuthEventType.EMAIL_VERIFICATION_SENT, user, Map.of());
            }
            auditService.log(AuditAction.EMAIL_VERIFICATION_SENT, user.getId(), true, "Email verification requested", httpRequest);
        });

        if (userOptional.isEmpty()) {
            auditService.log(AuditAction.EMAIL_VERIFICATION_SENT, null, true, "Email verification requested for non-existing account", httpRequest);
        }

        return new ApiMessageResponse("If the account exists, email verification instructions were sent");
    }

    @Transactional
    public ApiMessageResponse verifyEmail(VerifyEmailRequest request, HttpServletRequest httpRequest) {
        AuthUser user = verificationService.consumeEmailVerificationToken(request.token());
        user.setEmailVerified(true);
        userService.save(user);

        auditService.log(AuditAction.EMAIL_VERIFIED, user.getId(), true, "Email verified", httpRequest);
        publishEvent(AuthEventType.EMAIL_VERIFIED, user, Map.of());
        return new ApiMessageResponse("Email verified successfully");
    }

    @Transactional
    public OtpDispatchResponse sendOtp(SendOtpRequest request, HttpServletRequest httpRequest) {
        Optional<AuthUser> userOptional = userService.findByEmailOptional(request.email());
        String otpCode = null;

        if (userOptional.isPresent()) {
            AuthUser user = userOptional.get();
            otpCode = verificationService.issueOtpCode(user);
            auditService.log(AuditAction.OTP_SENT, user.getId(), true, "OTP sent", httpRequest);
            publishEvent(AuthEventType.OTP_SENT, user, Map.of());
        } else {
            auditService.log(AuditAction.OTP_SENT, null, true, "OTP requested for non-existing account", httpRequest);
        }

        String otpDebugCode = appAuthProperties.isExposeDebugOtp() ? otpCode : null;
        return new OtpDispatchResponse("If the account exists, OTP has been sent", otpDebugCode);
    }

    @Transactional
    public ApiMessageResponse verifyOtp(VerifyOtpRequest request, HttpServletRequest httpRequest) {
        AuthUser user = verificationService.consumeOtpCode(request.email(), request.code());
        user.setPhoneVerified(true);
        userService.save(user);

        auditService.log(AuditAction.OTP_VERIFIED, user.getId(), true, "OTP verified", httpRequest);
        publishEvent(AuthEventType.OTP_VERIFIED, user, Map.of());
        return new ApiMessageResponse("OTP verified successfully");
    }

    private void publishEvent(AuthEventType type, AuthUser user, Map<String, Object> metadata) {
        Map<String, Object> safeMetadata = new LinkedHashMap<>(metadata);
        safeMetadata.put("service", "authentication-api");
        authEventPublisher.publish(new AuthEvent(type, user.getId(), user.getEmail(), clock.instant(), safeMetadata));
    }
}
