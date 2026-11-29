package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.ClientProfileResponse;
import tn.services.client.api.dto.ChangePasswordRequest;
import tn.services.client.api.dto.UpdateClientProfileRequest;
import tn.services.client.service.ClientProfileService;

@RestController
@RequestMapping("/api/client/profile")
@PreAuthorize("hasRole('CLIENT')")
@Tag(name = "Client profile")
public class ClientProfileController {
    private final ClientProfileService profileService;

    public ClientProfileController(ClientProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping
    @Operation(summary = "Get the current client's profile and preferences")
    public ClientProfileResponse get(@AuthenticationPrincipal String userId) {
        return profileService.get(userId);
    }

    @PutMapping
    @Operation(summary = "Update profile, language, theme, and appointment reminder preference")
    public ClientProfileResponse update(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody UpdateClientProfileRequest request) {
        return profileService.update(userId, request);
    }

    @PostMapping("/password")
    @Operation(summary = "Change the current client's password and invalidate existing tokens")
    public org.springframework.http.ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody ChangePasswordRequest request) {
        profileService.changePassword(userId, request);
        return org.springframework.http.ResponseEntity.noContent().build();
    }
}
