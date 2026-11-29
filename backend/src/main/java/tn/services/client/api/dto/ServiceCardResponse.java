package tn.services.client.api.dto;

import java.math.BigDecimal;

public record ServiceCardResponse(
        String id,
        String title,
        String description,
        String category,
        String zone,
        BigDecimal price,
        boolean available,
        String providerId,
        String providerName,
        String providerDomain,
        Double latitude,
        Double longitude,
        double averageRating) {
}
