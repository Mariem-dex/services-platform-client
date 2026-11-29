package tn.services.client.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.RegistrationDecisionRequest;
import tn.services.client.api.dto.RegistrationResponse;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.UserAccount;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Service
public class RegistrationApprovalService {
    private final UserAccountRepository userAccounts;
    private final NotificationService notifications;

    public RegistrationApprovalService(UserAccountRepository userAccounts, NotificationService notifications) {
        this.userAccounts = userAccounts;
        this.notifications = notifications;
    }

    @Transactional
    public RegistrationResponse decide(String userId, RegistrationDecisionRequest decision) {
        UserAccount account = userAccounts.findById(userId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,
                        "REGISTRATION_NOT_FOUND", "Registration was not found."));
        if (account.getAccountStatus() != AccountStatus.PENDING_APPROVAL) {
            throw new BusinessException(HttpStatus.CONFLICT,
                    "REGISTRATION_ALREADY_DECIDED", "This registration has already been decided.");
        }
        account.setAccountStatus(decision.approved() ? AccountStatus.APPROVED : AccountStatus.REJECTED);
        String message = decision.approved()
                ? "Your account registration has been approved."
                : "Your account registration was not approved."
                    + (decision.reason() == null || decision.reason().isBlank() ? "" : " Reason: " + decision.reason().trim());
        notifications.create(account.getId(), null, "REGISTRATION_STATUS", message);
        return new RegistrationResponse(account.getId(), account.getRole(), account.getAccountStatus(), message);
    }
}
