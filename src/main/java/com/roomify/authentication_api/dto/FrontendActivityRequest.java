package com.roomify.authentication_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record FrontendActivityRequest(
        @NotBlank(message = "activityType is required")
        @Size(max = 100, message = "activityType must be at most 100 characters")
        String activityType,

        @Size(max = 255, message = "path must be at most 255 characters")
        String path,

        @Size(max = 2_000, message = "details must be at most 2000 characters")
        String details,

        Instant occurredAt
) {
}
