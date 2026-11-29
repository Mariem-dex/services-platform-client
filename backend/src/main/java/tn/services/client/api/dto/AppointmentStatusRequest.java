package tn.services.client.api.dto;

import jakarta.validation.constraints.NotNull;
import tn.services.client.domain.AppointmentStatus;

public record AppointmentStatusRequest(@NotNull AppointmentStatus status) {
}
