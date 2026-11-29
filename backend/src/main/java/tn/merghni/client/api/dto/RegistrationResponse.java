package tn.merghni.client.api.dto;

import tn.merghni.client.sharedstub.domain.AccountStatus;
import tn.merghni.client.sharedstub.domain.UserRole;

public record RegistrationResponse(
        String userId,
        UserRole role,
        AccountStatus status,
        String message) {
}
