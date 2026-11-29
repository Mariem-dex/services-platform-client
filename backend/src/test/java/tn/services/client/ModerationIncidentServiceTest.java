package tn.services.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.services.client.domain.ModerationIncident;
import tn.services.client.repository.AppointmentRepository;
import tn.services.client.repository.ModerationIncidentRepository;
import tn.services.client.repository.ReviewRepository;
import tn.services.client.service.ModerationIncidentService;
import tn.services.client.service.NotificationService;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@ExtendWith(MockitoExtension.class)
class ModerationIncidentServiceTest {
    @Mock
    private ModerationIncidentRepository incidents;
    @Mock
    private ProviderProfileRepository providers;
    @Mock
    private ReviewRepository reviews;
    @Mock
    private UserAccountRepository users;
    @Mock
    private AppointmentRepository appointments;
    @Mock
    private NotificationService notifications;

    @InjectMocks
    private ModerationIncidentService service;

    @Test
    void firstViolationRecordsAndNotifiesWarning() {
        when(incidents.countByUserIdAndSource("user-1", "AUTOMATIC")).thenReturn(0L);
        when(incidents.save(any(ModerationIncident.class))).thenAnswer(invocation -> {
            ModerationIncident incident = invocation.getArgument(0);
            incident.setId("incident-1");
            return incident;
        });

        ModerationIncident incident = service.recordAutomatic(
                "user-1", "REVIEW", "REVIEW", "appointment-1", "configured-term");

        assertThat(incident.getStatus()).isEqualTo("WARNING_ISSUED");
        assertThat(incident.getDecisionReason()).contains("First automated");
        verify(notifications).create("user-1", null, "MODERATION_WARNING",
                "Your content was blocked by the configured filter. This first incident has been recorded as a warning.");
    }

    @Test
    void repeatViolationRequiresHumanReviewWithoutAutomaticSuspension() {
        when(incidents.countByUserIdAndSource("user-1", "AUTOMATIC")).thenReturn(1L);
        when(incidents.save(any(ModerationIncident.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ModerationIncident incident = service.recordAutomatic(
                "user-1", "CHATBOT", "CHATBOT", null, "configured-term");

        assertThat(incident.getStatus()).isEqualTo("PENDING_REVIEW");
        assertThat(incident.getDecisionReason()).contains("human review");
        verify(notifications).create("user-1", null, "MODERATION_REVIEW",
                "Your content was blocked by the configured filter. The repeat incident has been recorded for human review; no automatic suspension was applied.");
    }
}
