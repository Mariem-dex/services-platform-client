package tn.services.client.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.AuthResponse;
import tn.services.client.api.dto.LoginRequest;
import tn.services.client.api.dto.RegisterRequest;
import tn.services.client.api.dto.RegistrationResponse;
import tn.services.client.security.JwtService;
import tn.services.client.sharedstub.domain.AccountStatus;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.domain.ProviderProfile;
import tn.services.client.sharedstub.service.ProviderProfileService;
import tn.services.client.sharedstub.domain.UserAccount;
import tn.services.client.sharedstub.domain.UserRole;
import tn.services.client.sharedstub.repository.ClientProfileRepository;
import tn.services.client.sharedstub.repository.ProviderProfileRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Service
public class AuthService {
    private final UserAccountRepository userAccounts;
    private final ClientProfileRepository clients;
    private final ProviderProfileRepository providers;
    private final ProviderProfileService providerProfileService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long tokenLifetimeMinutes;

    public AuthService(
            UserAccountRepository userAccounts,
            ClientProfileRepository clients,
            ProviderProfileRepository providers,
            ProviderProfileService providerProfileService,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @org.springframework.beans.factory.annotation.Value("${app.jwt.expiration-minutes:60}") long tokenLifetimeMinutes) {
        this.userAccounts = userAccounts;
        this.clients = clients;
        this.providers = providers;
        this.providerProfileService = providerProfileService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenLifetimeMinutes = tokenLifetimeMinutes;
    }


    @Transactional
    public RegistrationResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        String phone = normalizePhone(request.phone());
        if ((email == null && phone == null) || !request.hasContactMethod()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CONTACT_REQUIRED",
                    "Provide an email address or a phone number.");
        }
        if ((email != null && userAccounts.existsByEmailIgnoreCase(email))
                || (phone != null && userAccounts.existsByPhone(phone))) {
            throw new BusinessException(HttpStatus.CONFLICT, "ACCOUNT_EXISTS",
                    "An account already uses this email address or phone number.");
        }

        UserAccount account = new UserAccount();
        account.setName(request.name().trim());
        account.setEmail(email);
        account.setPhone(phone);
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        UserRole role = UserRole.valueOf(request.accountType());
        account.setRole(role);
        account.setAccountStatus(role == UserRole.CLIENT ? AccountStatus.APPROVED : AccountStatus.PENDING_APPROVAL);
        userAccounts.save(account);

        if (role == UserRole.CLIENT) {
            ClientProfile profile = new ClientProfile();
            profile.setUser(account);
            profile.setAddress(blankToNull(request.address()));
            clients.save(profile);
        } else {
            if (request.domain() == null || request.domain().isBlank()
                    || request.zone() == null || request.zone().isBlank()) {
                throw new BusinessException(HttpStatus.BAD_REQUEST, "PROVIDER_DETAILS_REQUIRED",
                        "A provider must supply a service domain and intervention zone.");
            }
            // Use ProviderProfileService to create profile with default availability
            ProviderProfile profile = new ProviderProfile();
            profile.setUser(account);
            profile.setDomain(request.domain().trim());
            profile.setZone(request.zone().trim());
            // Save profile and generate default availability windows
            // Save profile and generate default availability windows
            providerProfileService.createWithDefaultAvailability(profile);
        }
        return new RegistrationResponse(account.getId(), role, account.getAccountStatus(),
                "Registration submitted; administrator approval is required before protected actions.");
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String identifier = request.identifier().trim();
        UserAccount account = userAccounts.findByEmailIgnoreCaseOrPhone(identifier, identifier)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED,
                        "INVALID_CREDENTIALS", "The identifier or password is incorrect."));
        if (!passwordEncoder.matches(request.password(), account.getPasswordHash())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED,
                    "INVALID_CREDENTIALS", "The identifier or password is incorrect.");
        }
        if (account.getAccountStatus() == AccountStatus.PENDING_APPROVAL) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "ACCOUNT_PENDING_APPROVAL", "Your registration is awaiting administrator approval.");
        }
        if (account.getAccountStatus() == AccountStatus.REJECTED) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "ACCOUNT_REJECTED", "Your registration was not approved.");
        }
        if (account.getAccountStatus() == AccountStatus.SUSPENDED) {
            throw new BusinessException(HttpStatus.FORBIDDEN,
                    "ACCOUNT_SUSPENDED", "This account is currently suspended.");
        }
        return new AuthResponse(jwtService.issue(account), "Bearer",
                Instant.now().plus(tokenLifetimeMinutes, ChronoUnit.MINUTES),
                account.getId(), account.getName(), account.getRole());
    }

    @Transactional
    public void logout(String userId) {
        UserAccount account = userAccounts.findById(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "ACCOUNT_NOT_FOUND", "Account was not found."));
        account.setTokenVersion(account.getTokenVersion() + 1);
    }

    private String normalizeEmail(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
