package tn.services.client.api.dto;

import java.time.Instant;

public record ModerationIncidentResponse(
        String id,
        String source,
        String contentType,
        String targetType,
        String targetId,
        String status,
        String decisionReason,
        Instant createdAt) {
}
