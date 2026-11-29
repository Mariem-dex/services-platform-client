package tn.services.client.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.domain.Notification;
import tn.services.client.repository.NotificationRepository;

@Service
public class NotificationService {
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional
    public void create(String userId, String appointmentId, String type, String message) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setAppointmentId(appointmentId);
        notification.setType(type);
        notification.setMessage(message);
        notifications.save(notification);
    }

    @Transactional(readOnly = true)
    public List<Notification> findForUser(String userId) {
        return notifications.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public Notification markRead(String userId, String notificationId) {
        Notification notification = notifications.findById(notificationId)
                .filter(item -> item.getUserId().equals(userId))
                .orElseThrow(() -> new tn.services.client.api.BusinessException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "NOTIFICATION_NOT_FOUND",
                        "Notification was not found."));
        if (notification.getReadAt() == null) {
            notification.setReadAt(java.time.Instant.now());
        }
        return notification;
    }
}
