package tn.services.client.api.dto;

import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.UserRole;

public record RegistrationResponse(
        String userId,
        UserRole role,
        AccountStatus status,
        String message) {
}
