package tn.services.client.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.ModerationIncidentResponse;
import tn.services.client.api.dto.ModerationReportRequest;
import tn.services.client.domain.ModerationIncident;
import tn.services.client.domain.ModerationTargetType;
import tn.services.client.repository.AppointmentRepository;
import tn.services.client.repository.ModerationIncidentRepository;
import tn.services.client.repository.ReviewRepository;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Service
public class ModerationIncidentService {
    private final ModerationIncidentRepository incidents;
    private final ProviderProfileRepository providers;
    private final ReviewRepository reviews;
    private final UserAccountRepository users;
    private final AppointmentRepository appointments;
    private final NotificationService notifications;

    public ModerationIncidentService(
            ModerationIncidentRepository incidents,
            ProviderProfileRepository providers,
            ReviewRepository reviews,
            UserAccountRepository users,
            AppointmentRepository appointments,
            NotificationService notifications) {
        this.incidents = incidents;
        this.providers = providers;
        this.reviews = reviews;
        this.users = users;
        this.appointments = appointments;
        this.notifications = notifications;
    }

    @Transactional
    public ModerationIncident recordAutomatic(
            String userId, String contentType, String targetType, String targetId, String matchedTerm) {
        boolean firstAutomaticIncident = incidents.countByUserIdAndSource(userId, "AUTOMATIC") == 0;
        ModerationIncident incident = new ModerationIncident();
        incident.setUserId(userId);
        incident.setSource("AUTOMATIC");
        incident.setContentType(contentType);
        incident.setTargetType(targetType);
        incident.setTargetId(targetId);
        incident.setMatchedTerm(matchedTerm);
        incident.setStatus(firstAutomaticIncident ? "WARNING_ISSUED" : "PENDING_REVIEW");
        incident.setDecisionReason(firstAutomaticIncident ? "First automated content-filter violation; warning issued."
                : "Content blocked; repeat incident requires human review.");
        ModerationIncident saved = incidents.save(incident);

        String type = firstAutomaticIncident ? "MODERATION_WARNING" : "MODERATION_REVIEW";
        String message = firstAutomaticIncident
                ? "Your content was blocked by the configured filter. This first incident has been recorded as a warning."
                : "Your content was blocked by the configured filter. The repeat incident has been recorded for human review; no automatic suspension was applied.";
        notifications.create(userId, null, type, message);
        return saved;
    }

    @Transactional
    public ModerationIncident report(String userId, ModerationReportRequest request) {
        validateTarget(request.targetType(), request.targetId());
        ModerationIncident incident = new ModerationIncident();
        incident.setUserId(userId);
        incident.setSource("USER_REPORT");
        incident.setContentType(request.targetType().name());
        incident.setTargetType(request.targetType().name());
        incident.setTargetId(request.targetId());
        incident.setDetails(request.details().trim());
        incident.setStatus("PENDING_REVIEW");
        return incidents.save(incident);
    }

    @Transactional(readOnly = true)
    public List<ModerationIncidentResponse> findForUser(String userId) {
        return incidents.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(incident -> new ModerationIncidentResponse(
                        incident.getId(), incident.getSource(), incident.getContentType(),
                        incident.getTargetType(), incident.getTargetId(), incident.getStatus(),
                        incident.getDecisionReason(), incident.getCreatedAt()))
                .toList();
    }

    private void validateTarget(ModerationTargetType type, String targetId) {
        boolean exists = switch (type) {
            case PROVIDER -> providers.findByIdAndUser_AccountStatus(targetId, AccountStatus.APPROVED).isPresent();
            case REVIEW -> reviews.existsById(targetId);
            case USER -> users.existsById(targetId);
            case APPOINTMENT -> appointments.existsById(targetId);
        };
        if (!exists) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "REPORT_TARGET_NOT_FOUND",
                    "The content or account selected for reporting was not found.");
        }
    }
}
