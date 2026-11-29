package tn.services.client.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.domain.ModerationIncident;

public interface ModerationIncidentRepository extends JpaRepository<ModerationIncident, String> {
    Optional<ModerationIncident> findByIdAndUserId(String id, String userId);

    java.util.List<ModerationIncident> findByUserIdOrderByCreatedAtDesc(String userId);

    long countByUserIdAndSource(String userId, String source);
}
