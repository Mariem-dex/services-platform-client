package tn.services.client.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegistrationDecisionRequest(
        @NotNull Boolean approved,
        @Size(max = 500) String reason) {
}
