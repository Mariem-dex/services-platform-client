package tn.merghni.client.sharedstub.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.sharedstub.domain.ProviderProfile;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, String> {
    Optional<ProviderProfile> findByUser_Id(String userId);

    Optional<ProviderProfile> findByIdAndUser_AccountStatus(String id, tn.merghni.client.sharedstub.domain.AccountStatus accountStatus);
}
