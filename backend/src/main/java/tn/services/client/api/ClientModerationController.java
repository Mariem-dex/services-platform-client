package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.ModerationIncidentResponse;
import tn.services.client.api.dto.ModerationReportRequest;
import tn.services.client.api.dto.ModerationReportResponse;
import tn.services.client.service.ModerationIncidentService;

@RestController
@RequestMapping("/api/client/moderation")
@PreAuthorize("hasRole('CLIENT')")
@Tag(name = "Client reports and moderation")
public class ClientModerationController {
    private final ModerationIncidentService moderationIncidents;

    public ClientModerationController(ModerationIncidentService moderationIncidents) {
        this.moderationIncidents = moderationIncidents;
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Report a provider, review, user, or appointment for human moderation")
    public ModerationReportResponse report(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody ModerationReportRequest request) {
        var incident = moderationIncidents.report(userId, request);
        return new ModerationReportResponse(incident.getId(), incident.getStatus(),
                "The report was recorded for administrator review.");
    }

    @GetMapping("/incidents")
    @Operation(summary = "List moderation warnings and reports concerning the current client")
    public List<ModerationIncidentResponse> list(@AuthenticationPrincipal String userId) {
        return moderationIncidents.findForUser(userId);
    }
}
