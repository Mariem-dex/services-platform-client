package tn.merghni.client.api.dto;

public record ReviewSubmissionResponse(
        boolean published,
        ReviewResponse review,
        String moderationIncidentId,
        String message) {
}
