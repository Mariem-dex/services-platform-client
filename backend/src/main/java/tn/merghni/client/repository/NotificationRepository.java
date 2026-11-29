package tn.merghni.client.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.domain.Notification;

public interface NotificationRepository extends JpaRepository<Notification, String> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);
}
