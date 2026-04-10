package com.roomify.authentication_api.controller;

import com.roomify.authentication_api.constant.ApiPaths;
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
import com.roomify.authentication_api.enums.UserRole;
import com.roomify.authentication_api.exception.InvalidCredentialsException;
import com.roomify.authentication_api.security.SecurityUserPrincipal;
import com.roomify.authentication_api.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.AUTH_BASE)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.register(request, null, httpRequest));
    }

    @PostMapping("/register/tenant")
    public ResponseEntity<AuthResponse> registerTenant(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.register(request, UserRole.TENANT, httpRequest));
    }

    @PostMapping("/register/landlord")
    public ResponseEntity<AuthResponse> registerLandlord(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.register(request, UserRole.LANDLORD, httpRequest));
    }

    @PostMapping("/register/admin")
    public ResponseEntity<AuthResponse> registerAdmin(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.register(request, UserRole.ADMIN, httpRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiMessageResponse> logout(
            @RequestBody(required = false) LogoutRequest request,
            @AuthenticationPrincipal SecurityUserPrincipal principal,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.logout(request, principal, httpRequest));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.refresh(request, httpRequest));
    }

    @GetMapping("/me")
    public ResponseEntity<UserSummaryResponse> me(@AuthenticationPrincipal SecurityUserPrincipal principal) {
        if (principal == null) {
            throw new InvalidCredentialsException("User is not authenticated");
        }
        return ResponseEntity.ok(authService.me(principal));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiMessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.forgotPassword(request, httpRequest));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiMessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.resetPassword(request, httpRequest));
    }

    @PostMapping("/send-email-verification")
    public ResponseEntity<ApiMessageResponse> sendEmailVerification(
            @Valid @RequestBody SendEmailVerificationRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.sendEmailVerification(request, httpRequest));
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiMessageResponse> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.verifyEmail(request, httpRequest));
    }

    @PostMapping("/send-otp")
    public ResponseEntity<OtpDispatchResponse> sendOtp(
            @Valid @RequestBody SendOtpRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.sendOtp(request, httpRequest));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<ApiMessageResponse> verifyOtp(
            @Valid @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(authService.verifyOtp(request, httpRequest));
    }
}
