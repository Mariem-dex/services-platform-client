package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.service.ServiceCatalogService;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories")
public class CategoryController {
    private final ServiceCatalogService catalog;

    public CategoryController(ServiceCatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping
    @Operation(summary = "List all active service categories")
    public List<String> categories() {
        return catalog.categories();
    }
}
