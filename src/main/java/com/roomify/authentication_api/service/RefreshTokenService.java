package com.roomify.authentication_api.service;

import com.roomify.authentication_api.config.AppAuthProperties;
import com.roomify.authentication_api.exception.InvalidTokenException;
import com.roomify.authentication_api.model.AuthUser;
import com.roomify.authentication_api.model.RefreshTokenSession;
import com.roomify.authentication_api.repository.RefreshTokenSessionRepository;
import com.roomify.authentication_api.util.TokenGenerator;
import com.roomify.authentication_api.util.TokenHashingUtil;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RefreshTokenService {

    private final RefreshTokenSessionRepository refreshTokenSessionRepository;
    private final TokenGenerator tokenGenerator;
    private final TokenHashingUtil tokenHashingUtil;
    private final AppAuthProperties appAuthProperties;
    private final Clock clock;

    public RefreshTokenService(
            RefreshTokenSessionRepository refreshTokenSessionRepository,
            TokenGenerator tokenGenerator,
            TokenHashingUtil tokenHashingUtil,
            AppAuthProperties appAuthProperties,
            Clock clock
    ) {
        this.refreshTokenSessionRepository = refreshTokenSessionRepository;
        this.tokenGenerator = tokenGenerator;
        this.tokenHashingUtil = tokenHashingUtil;
        this.appAuthProperties = appAuthProperties;
        this.clock = clock;
    }

    @Transactional
    public String issueForUser(AuthUser user) {
        String rawToken = tokenGenerator.randomToken(64);
        String tokenHash = tokenHashingUtil.sha256(rawToken);

        RefreshTokenSession session = new RefreshTokenSession();
        session.setUser(user);
        session.setTokenHash(tokenHash);
        session.setExpiresAt(nowUtc().plus(appAuthProperties.getRefreshTokenTtl()));
        session.setRevoked(false);
        session.setRevokedAt(null);
        refreshTokenSessionRepository.save(session);

        return rawToken;
    }

    @Transactional(readOnly = true)
    public AuthUser validateAndGetUser(String rawToken) {
        return validateAndGetSession(rawToken).getUser();
    }

    @Transactional(readOnly = true)
    public RefreshTokenSession validateAndGetSession(String rawToken) {
        String tokenHash = tokenHashingUtil.sha256(rawToken);
        RefreshTokenSession session = refreshTokenSessionRepository.findByTokenHashAndRevokedFalse(tokenHash)
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));

        if (session.getExpiresAt().isBefore(nowUtc())) {
            throw new InvalidTokenException("Refresh token has expired");
        }
        return session;
    }

    @Transactional
    public String rotate(String rawToken) {
        RefreshTokenSession currentSession = validateAndGetSession(rawToken);
        currentSession.setRevoked(true);
        currentSession.setRevokedAt(nowUtc());
        refreshTokenSessionRepository.save(currentSession);
        return issueForUser(currentSession.getUser());
    }

    @Transactional
    public void revoke(String rawToken) {
        String tokenHash = tokenHashingUtil.sha256(rawToken);
        refreshTokenSessionRepository.findByTokenHashAndRevokedFalse(tokenHash).ifPresent(session -> {
            session.setRevoked(true);
            session.setRevokedAt(nowUtc());
            refreshTokenSessionRepository.save(session);
        });
    }

    @Transactional
    public void revokeAllForUser(AuthUser user) {
        List<RefreshTokenSession> sessions = refreshTokenSessionRepository.findAllByUserAndRevokedFalse(user);
        LocalDateTime now = nowUtc();
        for (RefreshTokenSession session : sessions) {
            session.setRevoked(true);
            session.setRevokedAt(now);
        }
        refreshTokenSessionRepository.saveAll(sessions);
    }

    private LocalDateTime nowUtc() {
        return LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC);
    }
}
