package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.RegistrationDecisionRequest;
import tn.services.client.api.dto.RegistrationResponse;
import tn.services.client.service.RegistrationApprovalService;

@RestController
@RequestMapping("/api/shared-stub/registrations")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Shared admin stub")
public class RegistrationApprovalController {
    private final RegistrationApprovalService approvalService;

    public RegistrationApprovalController(RegistrationApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @PatchMapping("/{userId}/decision")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Minimal admin stub to approve or reject a pending registration")
    public RegistrationResponse decide(
            @PathVariable String userId,
            @Valid @RequestBody RegistrationDecisionRequest decision) {
        return approvalService.decide(userId, decision);
    }
}
