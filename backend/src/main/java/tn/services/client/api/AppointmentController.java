package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.AppointmentResponse;
import tn.services.client.api.dto.AppointmentStatusRequest;
import tn.services.client.api.dto.CreateAppointmentRequest;
import tn.services.client.service.AppointmentService;

@RestController
@RequestMapping("/api/client/appointments")
@PreAuthorize("hasRole('CLIENT')")
@Tag(name = "Client appointments")
public class AppointmentController {
    private final AppointmentService appointments;

    public AppointmentController(AppointmentService appointments) {
        this.appointments = appointments;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Request a booking for an approved service")
    public AppointmentResponse create(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody CreateAppointmentRequest request) {
        return appointments.create(userId, request);
    }

    @GetMapping
    @Operation(summary = "List the current client's bookings")
    public List<AppointmentResponse> list(@AuthenticationPrincipal String userId) {
        return appointments.listForClient(userId);
    }

    @GetMapping("/{appointmentId}")
    @Operation(summary = "Read one booking owned by the current client")
    public AppointmentResponse get(
            @AuthenticationPrincipal String userId,
            @PathVariable String appointmentId) {
        return appointments.getForClient(userId, appointmentId);
    }

    @PatchMapping("/{appointmentId}/cancel")
    @Operation(summary = "Cancel a pending booking or one accepted at least 24 hours before service")
    public AppointmentResponse cancel(
            @AuthenticationPrincipal String userId,
            @PathVariable String appointmentId) {
        return appointments.cancel(userId, appointmentId);
    }
}
