package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.CreateReviewRequest;
import tn.services.client.api.dto.ModerationAppealRequest;
import tn.services.client.api.dto.ModerationAppealResponse;
import tn.services.client.api.dto.ReviewResponse;
import tn.services.client.api.dto.ReviewSubmissionResponse;
import tn.services.client.service.ReviewService;

@RestController
@RequestMapping("/api")
@Tag(name = "Client reviews and appeals")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping("/client/reviews")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Submit one review for an owned completed appointment")
    public ResponseEntity<ReviewSubmissionResponse> create(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody CreateReviewRequest request) {
        ReviewSubmissionResponse response = reviewService.create(userId, request);
        return ResponseEntity.status(response.published() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/reviews/provider/{providerId}")
    @Operation(summary = "Read published reviews for one provider")
    public List<ReviewResponse> findForProvider(@PathVariable String providerId) {
        return reviewService.findForProvider(providerId);
    }

    @GetMapping("/client/reviews")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "List published reviews written by the current client")
    public List<ReviewResponse> findForClient(@AuthenticationPrincipal String userId) {
        return reviewService.findForClient(userId);
    }

    @PostMapping("/client/moderation/appeals")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Contest a blocked review through the app")
    public ModerationAppealResponse appeal(
            @AuthenticationPrincipal String userId,
            @Valid @RequestBody ModerationAppealRequest request) {
        return reviewService.appeal(userId, request);
    }
}
