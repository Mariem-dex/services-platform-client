package tn.merghni.client.api.dto;

import java.time.Instant;
import tn.merghni.client.domain.AppointmentStatus;

public record AppointmentResponse(
        String id,
        String serviceId,
        String serviceTitle,
        String providerId,
        String providerName,
        Instant scheduledAt,
        AppointmentStatus status,
        boolean canCancel,
        boolean reviewSubmitted) {
}
