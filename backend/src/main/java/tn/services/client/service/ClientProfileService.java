package tn.services.client.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Objects;
import tn.services.client.api.BusinessException;
import tn.services.client.api.dto.ClientProfileResponse;
import tn.services.client.api.dto.ChangePasswordRequest;
import tn.services.client.api.dto.UpdateClientProfileRequest;
import tn.services.client.sharedstub.domain.ClientProfile;
import tn.services.client.sharedstub.domain.UserAccount;
import tn.services.client.sharedstub.repository.ClientProfileRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Service
public class ClientProfileService {
    private final ClientProfileRepository clients;
    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;

    public ClientProfileService(
            ClientProfileRepository clients,
            UserAccountRepository users,
            PasswordEncoder passwordEncoder) {
        this.clients = clients;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public ClientProfileResponse get(String userId) {
        return toResponse(findProfile(userId));
    }

    @Transactional
    public void changePassword(String userId, ChangePasswordRequest request) {
        UserAccount user = findProfile(userId).getUser();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CURRENT_PASSWORD_INVALID",
                    "The current password is incorrect.");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);
    }

    @Transactional
    public ClientProfileResponse update(String userId, UpdateClientProfileRequest request) {
        ClientProfile profile = findProfile(userId);
        UserAccount user = profile.getUser();
        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name().trim());
        }
        if (request.email() != null) {
            String email = request.email().isBlank() ? null : request.email().trim();
            if (email != null && users.findByEmailIgnoreCase(email)
                    .filter(existing -> !existing.getId().equals(userId)).isPresent()) {
                throw new BusinessException(HttpStatus.CONFLICT, "EMAIL_IN_USE",
                        "Another account already uses this email address.");
            }
            user.setEmail(email);
        }
        if (request.phone() != null) {
            String phone = request.phone().isBlank() ? null : request.phone().trim();
            if (phone != null && users.existsByPhone(phone)
                    && !Objects.equals(user.getPhone(), phone)) {
                throw new BusinessException(HttpStatus.CONFLICT, "PHONE_IN_USE",
                        "Another account already uses this phone number.");
            }
            user.setPhone(phone);
        }
        String effectiveEmail = request.email() == null ? user.getEmail() : request.email().trim();
        String effectivePhone = request.phone() == null ? user.getPhone() : request.phone().trim();
        if ((effectiveEmail == null || effectiveEmail.isBlank())
                && (effectivePhone == null || effectivePhone.isBlank())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "CONTACT_REQUIRED",
                    "At least one email address or phone number must remain on the account.");
        }
        profile.setAddress(request.address() == null || request.address().isBlank()
                ? null : request.address().trim());
        profile.setPreferredLanguage(request.preferredLanguage());
        profile.setTheme(request.theme());
        profile.setAppointmentReminders(request.appointmentReminders());
        return toResponse(profile);
    }

    private ClientProfile findProfile(String userId) {
        return clients.findByUser_Id(userId).orElseThrow(() -> new BusinessException(
                HttpStatus.NOT_FOUND, "CLIENT_PROFILE_NOT_FOUND", "Client profile was not found."));
    }

    private ClientProfileResponse toResponse(ClientProfile profile) {
        UserAccount user = profile.getUser();
        return new ClientProfileResponse(profile.getId(), user.getName(), user.getEmail(), user.getPhone(),
                profile.getAddress(), profile.getPreferredLanguage(), profile.getTheme(),
                profile.isAppointmentReminders(), user.getAccountStatus());
    }
}
