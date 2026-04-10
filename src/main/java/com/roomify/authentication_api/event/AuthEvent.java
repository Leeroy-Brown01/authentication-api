package com.roomify.authentication_api.event;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record AuthEvent(
        AuthEventType type,
        UUID userId,
        String email,
        Instant occurredAt,
        Map<String, Object> metadata
) {
}
