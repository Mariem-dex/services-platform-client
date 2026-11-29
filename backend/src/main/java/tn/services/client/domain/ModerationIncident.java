package tn.services.client.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "moderation_incident")
@Getter
@Setter
@NoArgsConstructor
public class ModerationIncident {
    @Id
    @Column(length = 36)
    private String id = UUID.randomUUID().toString();

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(nullable = false, length = 24)
    private String source = "AUTOMATIC";

    @Column(name = "content_type", nullable = false, length = 32)
    private String contentType;

    @Column(name = "target_type", length = 32)
    private String targetType;

    @Column(name = "target_id", length = 36)
    private String targetId;

    @Column(name = "matched_term", length = 100)
    private String matchedTerm;

    @Column(length = 1000)
    private String details;

    @Column(length = 16)
    private String severity;

    @Column(nullable = false, length = 24)
    private String status;

    @Column(name = "decision_reason", length = 500)
    private String decisionReason;

    @Column(name = "decided_by_user_id", length = 36)
    private String decidedByUserId;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void setCreatedAt() {
        createdAt = Instant.now();
    }
}
