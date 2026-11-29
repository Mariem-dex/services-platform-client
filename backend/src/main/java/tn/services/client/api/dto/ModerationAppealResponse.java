package tn.services.client.api.dto;

import java.time.Instant;

public record ModerationAppealResponse(
        String id,
        String incidentId,
        String status,
        Instant createdAt) {
}
