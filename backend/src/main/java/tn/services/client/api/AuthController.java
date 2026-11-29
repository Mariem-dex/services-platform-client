package tn.services.client.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.services.client.api.dto.AuthResponse;
import tn.services.client.api.dto.CurrentUserResponse;
import tn.services.client.api.dto.LoginRequest;
import tn.services.client.api.dto.RegisterRequest;
import tn.services.client.api.dto.RegistrationResponse;
import tn.services.client.service.AuthService;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
public class AuthController {
    private final AuthService authService;
    private final UserAccountRepository userAccounts;

    public AuthController(AuthService authService, UserAccountRepository userAccounts) {
        this.authService = authService;
        this.userAccounts = userAccounts;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a client or provider account awaiting admin approval")
    public RegistrationResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate using an email address or phone number")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Revoke the current bearer token")
    public void logout(@AuthenticationPrincipal String userId) {
        authService.logout(userId);
    }

    @GetMapping("/me")
    @Operation(summary = "Return the current authenticated account")
    public CurrentUserResponse currentUser(@AuthenticationPrincipal String userId) {
        var account = userAccounts.findById(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Account was not found."));
        return new CurrentUserResponse(account.getId(), account.getName(), account.getEmail(),
                account.getPhone(), account.getRole(), account.getAccountStatus());
    }
}
