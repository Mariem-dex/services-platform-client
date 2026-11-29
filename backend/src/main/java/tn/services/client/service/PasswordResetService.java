package tn.services.client.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.services.client.api.BusinessException;
import tn.services.client.domain.PasswordResetToken;
import tn.services.client.repository.PasswordResetTokenRepository;
import tn.services.client.sharedstub.repository.UserAccountRepository;

@Service
public class PasswordResetService {
    private final UserAccountRepository userAccounts;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetMailService mailService;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            UserAccountRepository userAccounts,
            PasswordResetTokenRepository resetTokens,
            PasswordEncoder passwordEncoder,
            PasswordResetMailService mailService) {
        this.userAccounts = userAccounts;
        this.resetTokens = resetTokens;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @Transactional
    public void request(String email) {
        mailService.ensureConfigured();
        var account = userAccounts.findByEmailIgnoreCase(email.trim()).orElse(null);
        if (account == null) {
            return;
        }
        resetTokens.findByUserIdAndUsedAtIsNull(account.getId()).forEach(token -> token.setUsedAt(Instant.now()));
        byte[] randomToken = new byte[32];
        secureRandom.nextBytes(randomToken);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomToken);

        PasswordResetToken resetToken = new PasswordResetToken();
        resetToken.setUserId(account.getId());
        resetToken.setTokenHash(hash(rawToken));
        resetToken.setExpiresAt(Instant.now().plus(30, ChronoUnit.MINUTES));
        resetTokens.save(resetToken);
        mailService.sendResetLink(email.trim(), rawToken);
    }

    @Transactional
    public void confirm(String rawToken, String newPassword) {
        PasswordResetToken resetToken = resetTokens.findByTokenHashAndUsedAtIsNull(hash(rawToken))
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new BusinessException(HttpStatus.BAD_REQUEST,
                        "RESET_TOKEN_INVALID", "The password reset link is invalid or expired."));
        var account = userAccounts.findById(resetToken.getUserId())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND,
                        "ACCOUNT_NOT_FOUND", "Account was not found."));
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        account.setTokenVersion(account.getTokenVersion() + 1);
        resetToken.setUsedAt(Instant.now());
        resetTokens.findByUserIdAndUsedAtIsNull(account.getId()).stream()
                .filter(token -> !token.getId().equals(resetToken.getId()))
                .forEach(token -> token.setUsedAt(Instant.now()));
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime.", exception);
        }
    }
}
