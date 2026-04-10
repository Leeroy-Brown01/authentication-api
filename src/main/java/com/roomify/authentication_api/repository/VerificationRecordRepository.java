package com.roomify.authentication_api.repository;

import com.roomify.authentication_api.enums.VerificationType;
import com.roomify.authentication_api.model.AuthUser;
import com.roomify.authentication_api.model.VerificationRecord;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VerificationRecordRepository extends JpaRepository<VerificationRecord, UUID> {

    Optional<VerificationRecord> findByTokenHashAndTypeAndUsedFalse(String tokenHash, VerificationType type);

    Optional<VerificationRecord> findByTokenHashAndTypeAndDeliveryTargetAndUsedFalse(
            String tokenHash,
            VerificationType type,
            String deliveryTarget
    );

    List<VerificationRecord> findAllByUserAndTypeAndUsedFalse(AuthUser user, VerificationType type);

    long deleteByUsedTrueAndUpdatedAtBefore(LocalDateTime cutoff);
}
