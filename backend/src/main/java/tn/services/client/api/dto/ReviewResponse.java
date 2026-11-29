package tn.services.client.api.dto;

import java.time.Instant;

public record ReviewResponse(
        String id,
        String appointmentId,
        String clientId,
        String providerId,
        int rating,
        String comment,
        Instant createdAt) {
}
