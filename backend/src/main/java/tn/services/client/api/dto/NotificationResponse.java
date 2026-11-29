package tn.services.client.api.dto;

import java.time.Instant;

public record NotificationResponse(
        String id,
        String appointmentId,
        String type,
        String message,
        boolean read,
        Instant createdAt) {
}
