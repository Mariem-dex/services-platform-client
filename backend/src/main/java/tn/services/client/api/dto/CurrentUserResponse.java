package tn.services.client.api.dto;

import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.UserRole;

public record CurrentUserResponse(
        String id,
        String name,
        String email,
        String phone,
        UserRole role,
        AccountStatus status) {
}
