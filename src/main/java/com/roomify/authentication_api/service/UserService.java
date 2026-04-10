package com.roomify.authentication_api.service;

import com.roomify.authentication_api.dto.RegisterRequest;
import com.roomify.authentication_api.enums.UserRole;
import com.roomify.authentication_api.exception.ConflictException;
import com.roomify.authentication_api.exception.ResourceNotFoundException;
import com.roomify.authentication_api.model.AuthUser;
import com.roomify.authentication_api.repository.AuthUserRepository;
import java.util.Optional;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AuthUserRepository authUserRepository, PasswordEncoder passwordEncoder) {
        this.authUserRepository = authUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthUser registerUser(RegisterRequest request, UserRole role) {
        if (authUserRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email already exists");
        }
        AuthUser user = new AuthUser();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());
        user.setRole(role);
        user.setEmailVerified(false);
        user.setPhoneVerified(false);
        user.setActive(true);
        return authUserRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AuthUser findByEmail(String email) {
        return authUserRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public Optional<AuthUser> findByEmailOptional(String email) {
        return authUserRepository.findByEmailIgnoreCase(email);
    }

    @Transactional(readOnly = true)
    public AuthUser findById(UUID userId) {
        return authUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public AuthUser save(AuthUser user) {
        return authUserRepository.save(user);
    }

    @Transactional
    public void updatePassword(AuthUser user, String rawPassword) {
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        authUserRepository.save(user);
    }

    @Transactional(readOnly = true)
    public boolean passwordMatches(AuthUser user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }
}
