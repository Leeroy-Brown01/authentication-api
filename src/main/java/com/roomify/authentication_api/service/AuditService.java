package com.roomify.authentication_api.service;

import com.roomify.authentication_api.audit.AuditContext;
import com.roomify.authentication_api.enums.AuditAction;
import com.roomify.authentication_api.model.SecurityAuditLog;
import com.roomify.authentication_api.repository.SecurityAuditLogRepository;
import com.roomify.authentication_api.util.RequestMetadataExtractor;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private final SecurityAuditLogRepository securityAuditLogRepository;
    private final RequestMetadataExtractor requestMetadataExtractor;
    private final Clock clock;

    public AuditService(
            SecurityAuditLogRepository securityAuditLogRepository,
            RequestMetadataExtractor requestMetadataExtractor,
            Clock clock
    ) {
        this.securityAuditLogRepository = securityAuditLogRepository;
        this.requestMetadataExtractor = requestMetadataExtractor;
        this.clock = clock;
    }

    @Transactional
    public void log(
            AuditAction action,
            UUID userId,
            boolean success,
            String details,
            HttpServletRequest request
    ) {
        log(action, userId, success, details, request, null);
    }

    @Transactional
    public void log(
            AuditAction action,
            UUID userId,
            boolean success,
            String details,
            HttpServletRequest request,
            Instant occurredAt
    ) {
        AuditContext context = request == null
                ? new AuditContext(userId, null, null)
                : requestMetadataExtractor.extract(userId, request);

        SecurityAuditLog entry = new SecurityAuditLog();
        entry.setUserId(userId);
        entry.setAction(action);
        entry.setSuccess(success);
        entry.setDetails(details);
        entry.setSourceIp(context.sourceIp());
        entry.setUserAgent(context.userAgent());
        entry.setOccurredAt(toUtcTime(occurredAt == null ? clock.instant() : occurredAt));
        securityAuditLogRepository.save(entry);
    }

    private LocalDateTime toUtcTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
    }
}
