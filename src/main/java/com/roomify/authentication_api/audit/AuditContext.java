package com.roomify.authentication_api.audit;

import java.util.UUID;

public record AuditContext(
        UUID userId,
        String sourceIp,
        String userAgent
) {
}
