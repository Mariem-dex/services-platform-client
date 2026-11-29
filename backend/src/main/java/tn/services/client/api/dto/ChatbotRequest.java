package tn.services.client.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChatbotRequest(
        @NotBlank @Size(max = 1000) String message,
        @NotBlank @Pattern(regexp = "fr|ar") String locale) {
}
