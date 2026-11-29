package tn.services.client.sharedstub.repository;

import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.sharedstub.domain.ProviderProfile;

public interface ProviderProfileRepository extends JpaRepository<ProviderProfile, String> {
    Optional<ProviderProfile> findByUser_Id(String userId);

    Optional<ProviderProfile> findByIdAndUser_AccountStatus(String id, tn.services.client.sharedstub.domain.AccountStatus accountStatus);

    List<ProviderProfile> findAllByUser_AccountStatusOrderByUser_NameAsc(
            tn.services.client.sharedstub.domain.AccountStatus accountStatus);
}
