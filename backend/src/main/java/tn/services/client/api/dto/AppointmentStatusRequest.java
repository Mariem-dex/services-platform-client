package tn.merghni.client.api.dto;

import jakarta.validation.constraints.NotNull;
import tn.merghni.client.domain.AppointmentStatus;

public record AppointmentStatusRequest(@NotNull AppointmentStatus status) {
}
