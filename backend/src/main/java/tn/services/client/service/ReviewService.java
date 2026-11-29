package tn.services.client.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.CreateReviewRequest;
import tn.services.client.api.dto.ModerationAppealRequest;
import tn.services.client.api.dto.ModerationAppealResponse;
import tn.services.client.api.dto.ReviewResponse;
import tn.services.client.api.dto.ReviewSubmissionResponse;
import tn.services.client.domain.Appointment;
import tn.services.client.domain.AppointmentStatus;
import tn.services.client.domain.ModerationAppeal;
import tn.services.client.domain.ModerationIncident;
import tn.services.client.domain.Review;
import tn.services.client.repository.AppointmentRepository;
import tn.services.client.repository.ModerationAppealRepository;
import tn.services.client.repository.ModerationIncidentRepository;
import tn.services.client.repository.ReviewRepository;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.repository.ClientProfileRepository;

@Service
public class ReviewService {
    private final ClientProfileRepository clients;
    private final AppointmentRepository appointments;
    private final ReviewRepository reviews;
    private final ModerationIncidentRepository incidents;
    private final ModerationAppealRepository appeals;
    private final ContentModerationService moderation;
    private final ModerationIncidentService moderationIncidents;

    public ReviewService(
            ClientProfileRepository clients,
            AppointmentRepository appointments,
            ReviewRepository reviews,
            ModerationIncidentRepository incidents,
            ModerationIncidentService moderationIncidents,
            ModerationAppealRepository appeals,
            ContentModerationService moderation) {
        this.clients = clients;
        this.appointments = appointments;
        this.reviews = reviews;
        this.incidents = incidents;
        this.moderationIncidents = moderationIncidents;
        this.appeals = appeals;
        this.moderation = moderation;
    }

    @Transactional
    public ReviewSubmissionResponse create(String userId, CreateReviewRequest request) {
        ClientProfile client = clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.FORBIDDEN, "CLIENT_PROFILE_REQUIRED", "An approved client profile is required."));
        Appointment appointment = appointments.findByIdAndClientId(request.appointmentId(), client.getId())
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "APPOINTMENT_NOT_FOUND", "Completed appointment was not found."));
        if (appointment.getStatus() != AppointmentStatus.COMPLETED) {
            throw new BusinessException(HttpStatus.CONFLICT, "SERVICE_NOT_COMPLETED",
                    "A review can only be submitted after the service is completed.");
        }
        if (reviews.existsByAppointmentId(appointment.getId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "REVIEW_ALREADY_EXISTS",
                    "A review has already been submitted for this appointment.");
        }

        String matchingTerm = moderation.matchingTerm(request.comment());
        if (matchingTerm != null) {
            var incident = moderationIncidents.recordAutomatic(
                    userId, "REVIEW", "REVIEW", appointment.getId(), matchingTerm);
            return new ReviewSubmissionResponse(false, null, incident.getId(),
                    "Review was blocked because it matched a configured moderation term.");
        }

        Review review = new Review();
        review.setAppointmentId(appointment.getId());
        review.setClientId(client.getId());
        review.setProviderId(appointment.getProviderId());
        review.setRating(request.rating());
        review.setComment(request.comment().trim());
        Review saved = reviews.save(review);
        return new ReviewSubmissionResponse(true, toResponse(saved), null, "Review published.");
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findForProvider(String providerId) {
        return reviews.findByProviderIdOrderByCreatedAtDesc(providerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findForClient(String userId) {
        ClientProfile client = clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "CLIENT_PROFILE_NOT_FOUND", "Client profile was not found."));
        return reviews.findByClientIdOrderByCreatedAtDesc(client.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ModerationAppealResponse appeal(String userId, ModerationAppealRequest request) {
        ModerationIncident incident = incidents.findByIdAndUserId(request.incidentId(), userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,
                        "MODERATION_INCIDENT_NOT_FOUND", "Moderation incident was not found."));
        if (!"AUTOMATIC".equals(incident.getSource())) {
            throw new BusinessException(HttpStatus.CONFLICT, "INCIDENT_NOT_CONTESTABLE",
                    "Only an automated moderation decision can be contested through this form.");
        }
        if (appeals.existsByIncidentId(incident.getId())) {
            throw new BusinessException(HttpStatus.CONFLICT, "APPEAL_ALREADY_EXISTS",
                    "An appeal has already been submitted for this moderation decision.");
        }
        ModerationAppeal appeal = new ModerationAppeal();
        appeal.setIncidentId(incident.getId());
        appeal.setUserId(userId);
        appeal.setReason(request.reason().trim());
        ModerationAppeal saved = appeals.save(appeal);
        return new ModerationAppealResponse(saved.getId(), saved.getIncidentId(),
                saved.getStatus(), saved.getCreatedAt());
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(review.getId(), review.getAppointmentId(), review.getClientId(),
                review.getProviderId(), review.getRating(), review.getComment(), review.getCreatedAt());
    }
}
