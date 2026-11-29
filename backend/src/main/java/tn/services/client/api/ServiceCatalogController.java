package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.time.LocalDate;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.ServiceCardResponse;
import tn.services.client.service.ServiceCatalogService;

@RestController
@RequestMapping("/api/services")
@Validated
@Tag(name = "Public service catalog")
public class ServiceCatalogController {
    private final ServiceCatalogService catalog;

    public ServiceCatalogController(ServiceCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    @Operation(summary = "Browse approved providers' services with optional filters and sorting")
    public List<ServiceCardResponse> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) @DecimalMin("0.0") @DecimalMax("5.0") Double minRating,
            @RequestParam(defaultValue = "relevance") String sort,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) LocalDate availableOn,
            @RequestParam(required = false) String providerId) {
        return catalog.search(category, zone, available, minRating, sort, latitude, longitude, availableOn, providerId);
    }

    @GetMapping("/categories")
    @Operation(summary = "List active administrator-managed service categories")
    public List<String> categories() {
        return catalog.categories();
    }

    @GetMapping("/{serviceId}")
    @Operation(summary = "Read a public service and its provider summary")
    public ServiceCardResponse get(@PathVariable String serviceId) {
        return catalog.get(serviceId);
    }
}
