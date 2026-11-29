package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.NotificationResponse;
import tn.services.client.domain.Notification;
import tn.services.client.service.NotificationService;

@RestController
@RequestMapping("/api/client/notifications")
@PreAuthorize("hasRole('CLIENT')")
@Tag(name = "Client notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    @Operation(summary = "List notifications belonging to the current client")
    public List<NotificationResponse> list(@AuthenticationPrincipal String userId) {
        return notificationService.findForUser(userId).stream()
                .map(NotificationController::toResponse)
                .toList();
    }

    @PatchMapping("/{notificationId}/read")
    @Operation(summary = "Mark one owned notification as read")
    public NotificationResponse markRead(
            @AuthenticationPrincipal String userId,
            @PathVariable String notificationId) {
        return toResponse(notificationService.markRead(userId, notificationId));
    }

    private static NotificationResponse toResponse(Notification item) {
        return new NotificationResponse(item.getId(), item.getAppointmentId(), item.getType(),
                item.getMessage(), item.getReadAt() != null, item.getCreatedAt());
    }
}
