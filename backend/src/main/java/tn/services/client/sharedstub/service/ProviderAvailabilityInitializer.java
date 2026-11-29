package tn.services.client.sharedstub.service;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import tn.services.client.sharedstub.domain.ProviderAvailability;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.repository.ProviderAvailabilityRepository;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * Ensures that every provider has at least one availability window. This is a safety net
 * for data that may have been created before the default‑availability logic existed.
 */
@Component
public class ProviderAvailabilityInitializer {

    private final ProviderProfileRepository providerRepo;
    private final ProviderAvailabilityRepository availabilityRepo;

    public ProviderAvailabilityInitializer(ProviderProfileRepository providerRepo,
                                          ProviderAvailabilityRepository availabilityRepo) {
        this.providerRepo = providerRepo;
        this.availabilityRepo = availabilityRepo;
    }

    @PostConstruct
    public void init() {
        providerRepo.findAll().forEach(provider -> {
            if (!availabilityRepo.existsByProvider_Id(provider.getId())) {
                // Create a 7‑day default window similar to ProviderProfileService
                LocalDate today = LocalDate.now(ZoneOffset.UTC);
                for (int day = 0; day < 7; day++) {
                    var date = today.plusDays(day);
                    ProviderAvailability window = new ProviderAvailability();
                    window.setProvider(provider);
                    window.setStartsAt(date.atStartOfDay().toInstant(ZoneOffset.UTC));
                    window.setEndsAt(date.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC));
                    availabilityRepo.save(window);
                }
            }
        });
    }
}
