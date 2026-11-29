package tn.merghni.client.api.dto;

import tn.merghni.client.sharedstub.domain.AccountStatus;
import tn.merghni.client.sharedstub.domain.UserRole;

public record CurrentUserResponse(
        String id,
        String name,
        String email,
        String phone,
        UserRole role,
        AccountStatus status) {
}
