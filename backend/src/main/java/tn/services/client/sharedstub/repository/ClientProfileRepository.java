package tn.merghni.client.sharedstub.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.sharedstub.domain.ClientProfile;

public interface ClientProfileRepository extends JpaRepository<ClientProfile, String> {
    Optional<ClientProfile> findByUser_Id(String userId);
}
