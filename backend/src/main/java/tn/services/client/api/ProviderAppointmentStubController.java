package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.AppointmentResponse;
import tn.services.client.api.dto.AppointmentStatusRequest;
import tn.services.client.service.AppointmentService;

@RestController
@RequestMapping("/api/shared-stub/provider/appointments")
@PreAuthorize("hasRole('PROVIDER')")
@Tag(name = "Shared provider stub")
public class ProviderAppointmentStubController {
    private final AppointmentService appointments;

    public ProviderAppointmentStubController(AppointmentService appointments) {
        this.appointments = appointments;
    }

    @PatchMapping("/{appointmentId}/status")
    @Operation(summary = "Minimal provider stub to accept, refuse, or complete a client appointment")
    public AppointmentResponse updateStatus(
            @AuthenticationPrincipal String userId,
            @PathVariable String appointmentId,
            @Valid @RequestBody AppointmentStatusRequest request) {
        return appointments.updateAsProvider(userId, appointmentId, request.status());
    }
}
