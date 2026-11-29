package tn.services.client.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.services.client.domain.ModerationTargetType;

public record ModerationReportRequest(
        @NotNull ModerationTargetType targetType,
        @NotBlank @Size(max = 36) String targetId,
        @NotBlank @Size(max = 1000) String details) {
}
