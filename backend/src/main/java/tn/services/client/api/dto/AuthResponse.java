package tn.services.client.api.dto;

import java.time.Instant;
import tn.services.client.sharedstub.domain.UserRole;

public record AuthResponse(
        String accessToken,
        String tokenType,
        Instant expiresAt,
        String userId,
        String name,
        UserRole role) {
}
