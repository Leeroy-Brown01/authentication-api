package com.roomify.authentication_api.service;

import com.roomify.authentication_api.config.AppAuthProperties;
import com.roomify.authentication_api.enums.VerificationType;
import com.roomify.authentication_api.exception.InvalidTokenException;
import com.roomify.authentication_api.model.AuthUser;
import com.roomify.authentication_api.model.VerificationRecord;
import com.roomify.authentication_api.repository.VerificationRecordRepository;
import com.roomify.authentication_api.util.TokenGenerator;
import com.roomify.authentication_api.util.TokenHashingUtil;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerificationService {

    private final VerificationRecordRepository verificationRecordRepository;
    private final TokenGenerator tokenGenerator;
    private final TokenHashingUtil tokenHashingUtil;
    private final AppAuthProperties appAuthProperties;
    private final Clock clock;

    public VerificationService(
            VerificationRecordRepository verificationRecordRepository,
            TokenGenerator tokenGenerator,
            TokenHashingUtil tokenHashingUtil,
            AppAuthProperties appAuthProperties,
            Clock clock
    ) {
        this.verificationRecordRepository = verificationRecordRepository;
        this.tokenGenerator = tokenGenerator;
        this.tokenHashingUtil = tokenHashingUtil;
        this.appAuthProperties = appAuthProperties;
        this.clock = clock;
    }

    @Transactional
    public String issueEmailVerificationToken(AuthUser user) {
        String rawToken = tokenGenerator.randomToken(48);
        saveToken(user, user.getEmail(), rawToken, VerificationType.EMAIL_VERIFICATION, appAuthProperties.getEmailVerificationTtl());
        return rawToken;
    }

    @Transactional
    public String issuePasswordResetToken(AuthUser user) {
        String rawToken = tokenGenerator.randomToken(48);
        saveToken(user, user.getEmail(), rawToken, VerificationType.PASSWORD_RESET, appAuthProperties.getPasswordResetTtl());
        return rawToken;
    }

    @Transactional
    public String issueOtpCode(AuthUser user) {
        String code = tokenGenerator.otpCode(6);
        saveToken(user, user.getEmail(), code, VerificationType.OTP, appAuthProperties.getOtpTtl());
        return code;
    }

    @Transactional
    public AuthUser consumeEmailVerificationToken(String rawToken) {
        VerificationRecord record = consumeActiveToken(rawToken, VerificationType.EMAIL_VERIFICATION);
        return record.getUser();
    }

    @Transactional
    public AuthUser consumePasswordResetToken(String rawToken) {
        VerificationRecord record = consumeActiveToken(rawToken, VerificationType.PASSWORD_RESET);
        return record.getUser();
    }

    @Transactional
    public AuthUser consumeOtpCode(String email, String code) {
        String normalizedEmail = email.trim().toLowerCase();
        String tokenHash = tokenHashingUtil.sha256(code);
        VerificationRecord record = verificationRecordRepository
                .findByTokenHashAndTypeAndDeliveryTargetAndUsedFalse(tokenHash, VerificationType.OTP, normalizedEmail)
                .orElseThrow(() -> new InvalidTokenException("OTP code is invalid"));

        if (record.getExpiresAt().isBefore(nowUtc())) {
            throw new InvalidTokenException("OTP code has expired");
        }

        record.setUsed(true);
        record.setUsedAt(nowUtc());
        verificationRecordRepository.save(record);
        return record.getUser();
    }

    private void saveToken(
            AuthUser user,
            String deliveryTarget,
            String rawToken,
            VerificationType type,
            java.time.Duration ttl
    ) {
        expireOpenTokens(user, type);

        VerificationRecord record = new VerificationRecord();
        record.setUser(user);
        record.setDeliveryTarget(deliveryTarget);
        record.setTokenHash(tokenHashingUtil.sha256(rawToken));
        record.setType(type);
        record.setExpiresAt(nowUtc().plus(ttl));
        record.setUsed(false);
        record.setUsedAt(null);
        verificationRecordRepository.save(record);
    }

    private VerificationRecord consumeActiveToken(String rawToken, VerificationType type) {
        String tokenHash = tokenHashingUtil.sha256(rawToken);
        VerificationRecord record = verificationRecordRepository.findByTokenHashAndTypeAndUsedFalse(tokenHash, type)
                .orElseThrow(() -> new InvalidTokenException("Token is invalid"));

        if (record.getExpiresAt().isBefore(nowUtc())) {
            throw new InvalidTokenException("Token has expired");
        }

        record.setUsed(true);
        record.setUsedAt(nowUtc());
        return verificationRecordRepository.save(record);
    }

    private void expireOpenTokens(AuthUser user, VerificationType type) {
        List<VerificationRecord> records = verificationRecordRepository.findAllByUserAndTypeAndUsedFalse(user, type);
        LocalDateTime now = nowUtc();
        for (VerificationRecord record : records) {
            record.setUsed(true);
            record.setUsedAt(now);
        }
        verificationRecordRepository.saveAll(records);
    }

    private LocalDateTime nowUtc() {
        return LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC);
    }
}
