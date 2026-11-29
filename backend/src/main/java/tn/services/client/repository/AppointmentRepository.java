package tn.merghni.client.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.domain.Appointment;

public interface AppointmentRepository extends JpaRepository<Appointment, String> {
    List<Appointment> findByClientIdOrderByScheduledAtDesc(String clientId);

    Optional<Appointment> findByIdAndClientId(String id, String clientId);

    Optional<Appointment> findByIdAndProviderId(String id, String providerId);
}
