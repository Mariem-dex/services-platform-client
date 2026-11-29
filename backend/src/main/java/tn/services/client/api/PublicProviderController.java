package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.ProviderSummaryResponse;
import tn.services.client.api.BusinessException;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;

@RestController
@RequestMapping("/api/providers")
@Tag(name = "Public provider summaries")
public class PublicProviderController {
    private final ProviderProfileRepository providers;

    public PublicProviderController(ProviderProfileRepository providers) {
        this.providers = providers;
    }

    @GetMapping("/{providerId}")
    @Operation(summary = "Read a public summary for an approved provider")
    public ProviderSummaryResponse get(@PathVariable String providerId) {
        var provider = providers.findByIdAndUser_AccountStatus(providerId, AccountStatus.APPROVED)
                .orElseThrow(() -> new BusinessException(
                        HttpStatus.NOT_FOUND, "PROVIDER_NOT_FOUND", "Provider was not found."));
        return new ProviderSummaryResponse(provider.getId(), provider.getUser().getName(),
                provider.getDomain(), provider.getZone(), provider.getLatitude(), provider.getLongitude());
    }
}
