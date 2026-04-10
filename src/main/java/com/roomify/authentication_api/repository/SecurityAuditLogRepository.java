package com.roomify.authentication_api.repository;

import com.roomify.authentication_api.model.SecurityAuditLog;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SecurityAuditLogRepository extends JpaRepository<SecurityAuditLog, UUID> {
}
