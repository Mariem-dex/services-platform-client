package tn.services.client.api.dto;

public record ReviewSubmissionResponse(
        boolean published,
        ReviewResponse review,
        String moderationIncidentId,
        String message) {
}
