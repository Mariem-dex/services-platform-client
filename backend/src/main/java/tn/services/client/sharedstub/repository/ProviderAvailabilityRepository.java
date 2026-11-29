package tn.services.client.sharedstub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.services.client.sharedstub.domain.ProviderAvailability;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderAvailability, String> {
    boolean existsByProvider_IdAndStartsAtLessThanAndEndsAtGreaterThan(
            String providerId, java.time.Instant dayEnd, java.time.Instant dayStart);

    boolean existsByProvider_IdAndStartsAtLessThanEqualAndEndsAtGreaterThan(
            String providerId, java.time.Instant requestedAt, java.time.Instant requestedAtInclusive);
    boolean existsByProvider_Id(String providerId);
}
