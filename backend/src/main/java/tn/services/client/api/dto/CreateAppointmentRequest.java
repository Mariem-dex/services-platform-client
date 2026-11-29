package tn.services.client.api.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

public record CreateAppointmentRequest(
        @NotBlank String serviceId,
        @NotNull @Future Instant scheduledAt) {
}
