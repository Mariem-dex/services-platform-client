package tn.merghni.client.sharedstub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.merghni.client.sharedstub.domain.ProviderAvailability;

public interface ProviderAvailabilityRepository extends JpaRepository<ProviderAvailability, String> {
    boolean existsByProvider_IdAndStartsAtLessThanAndEndsAtGreaterThan(
            String providerId, java.time.Instant dayEnd, java.time.Instant dayStart);

    boolean existsByProvider_IdAndStartsAtLessThanEqualAndEndsAtGreaterThan(
            String providerId, java.time.Instant requestedAt, java.time.Instant requestedAtInclusive);
}
