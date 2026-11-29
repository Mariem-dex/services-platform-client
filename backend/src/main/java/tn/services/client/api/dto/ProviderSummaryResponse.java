package tn.services.client.api.dto;

public record ProviderSummaryResponse(
        String id,
        String name,
        String domain,
        String zone,
        Double latitude,
        Double longitude) {
}
