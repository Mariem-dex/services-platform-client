package tn.services.client.api.dto;

import java.util.List;

public record ChatbotResponse(
        String reply,
        String suggestedCategory,
        List<ServiceCardResponse> services,
        boolean blocked,
        String moderationIncidentId) {
}
