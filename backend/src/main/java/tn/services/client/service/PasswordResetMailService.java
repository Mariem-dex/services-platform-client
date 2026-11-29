package tn.services.client.service;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import tn.services.client.api.BusinessException;

@Service
public class PasswordResetMailService {
    private final ObjectProvider<JavaMailSender> mailSenders;
    private final String smtpHost;
    private final String senderAddress;
    private final String frontendUrl;

    public PasswordResetMailService(
            ObjectProvider<JavaMailSender> mailSenders,
            @Value("${spring.mail.host:}") String smtpHost,
            @Value("${SMTP_SENDER:}") String senderAddress,
            @Value("${app.password-reset.frontend-url}") String frontendUrl) {
        this.mailSenders = mailSenders;
        this.smtpHost = smtpHost;
        this.senderAddress = senderAddress;
        this.frontendUrl = frontendUrl;
    }

    public void sendResetLink(String recipient, String token) {
        ensureConfigured();
        JavaMailSender mailSender = mailSenders.getIfAvailable();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(senderAddress);
        message.setTo(recipient);
        message.setSubject("Reset your Services password");
        message.setText("Use this one-time link within 30 minutes:\n"
                + frontendUrl + "?token=" + token
                + "\nIf you did not request a reset, ignore this message.");
        try {
            mailSender.send(message);
        } catch (MailException exception) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "PASSWORD_RESET_DELIVERY_FAILED",
                    "The password recovery email could not be sent. Please try again later.");
        }
    }

    public void ensureConfigured() {
        if (smtpHost.isBlank() || senderAddress.isBlank() || mailSenders.getIfAvailable() == null) {
            throw new BusinessException(HttpStatus.SERVICE_UNAVAILABLE, "PASSWORD_RESET_NOT_CONFIGURED",
                    "Password recovery is unavailable until SMTP settings are configured.");
        }
    }
}
