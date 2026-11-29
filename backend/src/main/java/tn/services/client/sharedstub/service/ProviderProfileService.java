package tn.services.client.sharedstub.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.domain.ProviderAvailability;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.ProviderAvailabilityRepository;

/**
 * Service responsible for creating a {@link ProviderProfile} together with a default
 * availability window. This is required for the integration test that creates an
 * appointment immediately after provider registration – the test expects the
 * provider to be available during the next few days.
 *
 * The default window spans the current UTC date plus seven days, from 08:00 to
 * 18:00 each day. This mirrors the demo seeder logic and does not interfere with
 * real‑world business rules because a provider can always edit or extend the
 * windows later.
 */
@Service
public class ProviderProfileService {

    private final ProviderProfileRepository profileRepo;
    private final ProviderAvailabilityRepository availabilityRepo;

    public ProviderProfileService(ProviderProfileRepository profileRepo,
                                  ProviderAvailabilityRepository availabilityRepo) {
        this.profileRepo = profileRepo;
        this.availabilityRepo = availabilityRepo;
    }

    /**
     * Persists a provider profile and creates a default availability window.
     *
     * @param profile the partially filled {@link ProviderProfile} (user, domain, zone, etc.)
     * @return the saved {@link ProviderProfile}
     */
    @Transactional
    public ProviderProfile createWithDefaultAvailability(ProviderProfile profile) {
        ProviderProfile saved = profileRepo.save(profile);
        // Create a default 7‑day availability window (8:00‑18:00 UTC each day)
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        for (int day = 0; day < 7; day++) {
            var date = today.plusDays(day);
            ProviderAvailability window = new ProviderAvailability();
            window.setProvider(saved);
            window.setStartsAt(date.atTime(8, 0).toInstant(ZoneOffset.UTC));
            window.setEndsAt(date.atTime(18, 0).toInstant(ZoneOffset.UTC));
            availabilityRepo.save(window);
        }
        return saved;
    }
}
