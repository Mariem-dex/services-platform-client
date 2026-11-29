package tn.services.client.api.dto;

import tn.services.client.sharedstub.domain.AccountStatus;

public record ClientProfileResponse(
        String id,
        String name,
        String email,
        String phone,
        String address,
        String preferredLanguage,
        String theme,
        boolean appointmentReminders,
        AccountStatus accountStatus) {
}
