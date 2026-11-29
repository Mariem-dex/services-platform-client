package tn.services.client.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 120) String name,
        @Email @Size(max = 254) String email,
        @Pattern(regexp = "^\\+?[0-9]{6,20}$", message = "Enter a valid phone number.")
                String phone,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Pattern(regexp = "CLIENT|PROVIDER") String accountType,
        @Size(max = 255) String address,
        @Size(max = 120) String domain,
        @Size(max = 160) String zone) {
    public boolean hasContactMethod() {
        return (email != null && !email.isBlank()) || (phone != null && !phone.isBlank());
    }
}
