package com.roomify.authentication_api.repository;

import com.roomify.authentication_api.model.AuthUser;
import com.roomify.authentication_api.model.RefreshTokenSession;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenSessionRepository extends JpaRepository<RefreshTokenSession, UUID> {

    Optional<RefreshTokenSession> findByTokenHashAndRevokedFalse(String tokenHash);

    List<RefreshTokenSession> findAllByUserAndRevokedFalse(AuthUser user);

    void deleteByUserAndRevokedTrue(AuthUser user);
}
