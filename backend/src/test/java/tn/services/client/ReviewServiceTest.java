package tn.services.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.CreateReviewRequest;
import tn.services.client.domain.Appointment;
import tn.services.client.domain.AppointmentStatus;
import tn.services.client.domain.ModerationIncident;
import tn.services.client.domain.Review;
import tn.services.client.repository.AppointmentRepository;
import tn.services.client.repository.ModerationAppealRepository;
import tn.services.client.repository.ModerationIncidentRepository;
import tn.services.client.repository.ReviewRepository;
import tn.services.client.service.ContentModerationService;
import tn.services.client.service.ModerationIncidentService;
import tn.services.client.service.ReviewService;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.repository.ClientProfileRepository;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {
    @Mock
    private ClientProfileRepository clients;
    @Mock
    private AppointmentRepository appointments;
    @Mock
    private ReviewRepository reviews;
    @Mock
    private ModerationIncidentRepository incidents;
    @Mock
    private ModerationAppealRepository appeals;
    @Mock
    private ContentModerationService moderation;
    @Mock
    private ModerationIncidentService moderationIncidents;

    @InjectMocks
    private ReviewService reviewService;

    private ClientProfile client;
    private Appointment appointment;

    @BeforeEach
    void setUp() {
        client = new ClientProfile();
        client.setId("client-profile");
        appointment = new Appointment();
        appointment.setId("appointment-1");
        appointment.setClientId(client.getId());
        appointment.setProviderId("provider-1");
    }

    @Test
    void refusesReviewUntilAppointmentIsCompleted() {
        appointment.setStatus(AppointmentStatus.ACCEPTED);
        when(clients.findByUser_Id("user-1")).thenReturn(Optional.of(client));
        when(appointments.findByIdAndClientId("appointment-1", "client-profile"))
                .thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> reviewService.create(
                "user-1", new CreateReviewRequest("appointment-1", 5, "Great service.")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("only be submitted after the service is completed");
    }

    @Test
    void blocksConfiguredTermsAndCreatesAContestableModerationIncident() {
        appointment.setStatus(AppointmentStatus.COMPLETED);
        when(clients.findByUser_Id("user-1")).thenReturn(Optional.of(client));
        when(appointments.findByIdAndClientId("appointment-1", "client-profile"))
                .thenReturn(Optional.of(appointment));
        when(reviews.existsByAppointmentId("appointment-1")).thenReturn(false);
        when(moderation.matchingTerm("contains badword")).thenReturn("badword");
        ModerationIncident incident = new ModerationIncident();
        incident.setId("incident-1");
        when(moderationIncidents.recordAutomatic("user-1", "REVIEW", "REVIEW", "appointment-1", "badword"))
                .thenReturn(incident);

        var result = reviewService.create(
                "user-1", new CreateReviewRequest("appointment-1", 1, "contains badword"));

        assertThat(result.published()).isFalse();
        assertThat(result.moderationIncidentId()).isEqualTo("incident-1");
        verify(moderationIncidents).recordAutomatic("user-1", "REVIEW", "REVIEW", "appointment-1", "badword");
    }
}
