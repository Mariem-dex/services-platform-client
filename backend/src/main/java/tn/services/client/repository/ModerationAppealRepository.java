package tn.merghni.client.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.domain.ModerationAppeal;

public interface ModerationAppealRepository extends JpaRepository<ModerationAppeal, String> {
    boolean existsByIncidentId(String incidentId);
}
