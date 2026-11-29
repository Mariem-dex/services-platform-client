package tn.services.client.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.AppointmentResponse;
import tn.services.client.api.dto.CreateAppointmentRequest;
import tn.services.client.domain.Appointment;
import tn.services.client.domain.AppointmentStatus;
import tn.services.client.repository.AppointmentRepository;
import tn.services.client.repository.ReviewRepository;
import tn.services.client.service.NotificationService;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.domain.ServiceOffering;
import tn.services.client.sharedstub.repository.ClientProfileRepository;
import tn.services.client.sharedstub.repository.ProviderAvailabilityRepository;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.ServiceOfferingRepository;

@Service
public class AppointmentService {
    private static final Duration CANCELLATION_CUTOFF = Duration.ofHours(24);

    private final AppointmentRepository appointments;
    private final ClientProfileRepository clients;
    private final ProviderProfileRepository providers;
    private final ServiceOfferingRepository services;
    private final NotificationService notifications;
    private final ReviewRepository reviews;
    private final ProviderAvailabilityRepository availabilityWindows;

    public AppointmentService(
            AppointmentRepository appointments,
            ClientProfileRepository clients,
            ProviderProfileRepository providers,
            ServiceOfferingRepository services,
            NotificationService notifications,
            ReviewRepository reviews,
            ProviderAvailabilityRepository availabilityWindows) {
        this.appointments = appointments;
        this.clients = clients;
        this.providers = providers;
        this.services = services;
        this.notifications = notifications;
        this.reviews = reviews;
        this.availabilityWindows = availabilityWindows;
    }

    @Transactional
    public AppointmentResponse create(String userId, CreateAppointmentRequest request) {
        ClientProfile client = clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.FORBIDDEN, "CLIENT_PROFILE_REQUIRED", "An approved client profile is required."));
        ServiceOffering service = services.findById(request.serviceId())
                .filter(item -> item.getProvider().getUser().getAccountStatus() == AccountStatus.APPROVED)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "SERVICE_NOT_FOUND", "Service was not found or is unavailable."));
        if (!service.isAvailable()) {
            throw new BusinessException(HttpStatus.CONFLICT, "SERVICE_UNAVAILABLE",
                    "This service is not currently accepting requests.");
        }
        if (!availabilityWindows.existsByProvider_IdAndStartsAtLessThanEqualAndEndsAtGreaterThan(
                service.getProvider().getId(), request.scheduledAt(), request.scheduledAt())) {
            throw new BusinessException(HttpStatus.CONFLICT, "PROVIDER_UNAVAILABLE",
                    "The provider has no availability window at the requested time.");
        }

        Appointment appointment = new Appointment();
        appointment.setClientId(client.getId());
        appointment.setProviderId(service.getProvider().getId());
        appointment.setServiceId(service.getId());
        appointment.setScheduledAt(request.scheduledAt());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointments.save(appointment);
        notifyParties(appointment, "PENDING", "A new service request is pending.");
        return toResponse(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> listForClient(String userId) {
        ClientProfile client = clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "CLIENT_PROFILE_NOT_FOUND", "Client profile was not found."));
        return appointments.findByClientIdOrderByScheduledAtDesc(client.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AppointmentResponse getForClient(String userId, String appointmentId) {
        ClientProfile client = clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "CLIENT_PROFILE_NOT_FOUND", "Client profile was not found."));
        Appointment appointment = appointments.findByIdAndClientId(appointmentId, client.getId())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND", "Appointment was not found."));
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse cancel(String userId, String appointmentId) {
        ClientProfile client = clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "CLIENT_PROFILE_NOT_FOUND", "Client profile was not found."));
        Appointment appointment = appointments.findByIdAndClientId(appointmentId, client.getId())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND", "Appointment was not found."));
        if (appointment.getStatus() == AppointmentStatus.PENDING) {
            changeStatus(appointment, AppointmentStatus.CANCELLED, "The client cancelled the request.");
        } else if (appointment.getStatus() == AppointmentStatus.ACCEPTED) {
            Instant cancellationDeadline = appointment.getScheduledAt().minus(CANCELLATION_CUTOFF);
            if (Instant.now().isAfter(cancellationDeadline)) {
                throw new BusinessException(HttpStatus.CONFLICT, "CANCELLATION_WINDOW_CLOSED",
                        "An accepted appointment can only be cancelled at least 24 hours before the service.");
            }
            changeStatus(appointment, AppointmentStatus.CANCELLED, "The client cancelled the appointment.");
        } else {
            throw new BusinessException(HttpStatus.CONFLICT, "APPOINTMENT_NOT_CANCELLABLE",
                    "This appointment can no longer be cancelled.");
        }
        return toResponse(appointment);
    }

    @Transactional
    public AppointmentResponse updateAsProvider(
            String userId, String appointmentId, AppointmentStatus requestedStatus) {
        ProviderProfile provider = providers.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.FORBIDDEN, "PROVIDER_PROFILE_REQUIRED", "A provider profile is required."));
        Appointment appointment = appointments.findByIdAndProviderId(appointmentId, provider.getId())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND", "Appointment was not found."));
        boolean validTransition = (appointment.getStatus() == AppointmentStatus.PENDING
                    && (requestedStatus == AppointmentStatus.ACCEPTED || requestedStatus == AppointmentStatus.REFUSED))
                || (appointment.getStatus() == AppointmentStatus.ACCEPTED
                    && requestedStatus == AppointmentStatus.COMPLETED);
        if (!validTransition) {
            throw new BusinessException(HttpStatus.CONFLICT, "INVALID_APPOINTMENT_TRANSITION",
                    "The requested appointment status transition is not allowed.");
        }
        changeStatus(appointment, requestedStatus, "The appointment status changed to " + requestedStatus + ".");
        return toResponse(appointment);
    }

    private void changeStatus(Appointment appointment, AppointmentStatus status, String message) {
        appointment.setStatus(status);
        notifyParties(appointment, status.name(), message);
    }

    private void notifyParties(Appointment appointment, String type, String message) {
        ClientProfile client = clients.findById(appointment.getClientId())
                .orElseThrow(() -> new IllegalStateException("Appointment references a missing client profile."));
        ProviderProfile provider = providers.findById(appointment.getProviderId())
                .orElseThrow(() -> new IllegalStateException("Appointment references a missing provider profile."));
        notifications.create(client.getUser().getId(), appointment.getId(), type, message);
        notifications.create(provider.getUser().getId(), appointment.getId(), type, message);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        ServiceOffering service = services.findById(appointment.getServiceId())
                .orElseThrow(() -> new IllegalStateException("Appointment references a missing service."));
        ProviderProfile provider = providers.findById(appointment.getProviderId())
                .orElseThrow(() -> new IllegalStateException("Appointment references a missing provider profile."));
        boolean canCancel = appointment.getStatus() == AppointmentStatus.PENDING
                || (appointment.getStatus() == AppointmentStatus.ACCEPTED
                    && !Instant.now().isAfter(appointment.getScheduledAt().minus(CANCELLATION_CUTOFF)));
        return new AppointmentResponse(appointment.getId(), service.getId(), service.getTitle(),
                provider.getId(), provider.getUser().getName(), appointment.getScheduledAt(),
                appointment.getStatus(), canCancel, reviews.existsByAppointmentId(appointment.getId()));
    }
}
