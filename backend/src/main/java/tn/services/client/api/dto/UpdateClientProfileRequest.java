package tn.services.client.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateClientProfileRequest(
        @Size(max = 120) String name,
        @Email @Size(max = 254) String email,
        @Pattern(regexp = "^$|^\\+?[0-9]{6,20}$", message = "Enter a valid phone number.")
                String phone,
        @Size(max = 255) String address,
        @NotBlank @Pattern(regexp = "fr|ar") String preferredLanguage,
        @NotBlank @Pattern(regexp = "light|dark|system") String theme,
        boolean appointmentReminders) {
}
