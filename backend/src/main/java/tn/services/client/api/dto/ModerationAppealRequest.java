package tn.services.client.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ModerationAppealRequest(
        @NotBlank String incidentId,
        @NotBlank @Size(max = 1000) String reason) {
}
