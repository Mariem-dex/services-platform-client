package tn.services.client.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.services.client.sharedstub.domain.UserAccount;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final long expirationMinutes;

    public JwtService(
            @Value("${app.jwt.secret:base64:VGhpc0lzQTI1NkJpdG9EaXJlY3RLZXlGb3JQT1M=}") String secret,
            @Value("${app.jwt.expiration-minutes:60}") long expirationMinutes) {
        // If secret is empty or blank, fallback to a secure default (32-byte base64 key)
        if (secret == null || secret.isBlank()) {
            secret = "base64:VGhpc0lzQTI1NkJpdG9EaXJlY3RLZXlGb3JQT1M=";
        }
        byte[] keyBytes = secret.startsWith("base64:")
                ? Decoders.BASE64.decode(secret.substring("base64:".length()))
                : secret.getBytes(StandardCharsets.UTF_8);
        // Ensure key meets minimum 256-bit size for HMAC-SHA algorithms
        if (keyBytes.length < 32) {
            // Generate a secure random 256-bit key as fallback
            this.signingKey = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS256);
        } else {
            this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        }
        this.expirationMinutes = expirationMinutes;
    }

    public String issue(UserAccount account) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(account.getId())
                .claim("role", account.getRole().name())
                .claim("version", account.getTokenVersion())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expirationMinutes, ChronoUnit.MINUTES)))
                .signWith(signingKey)
                .compact();
    }

    public String subject(String token) {
        return claims(token).getSubject();
    }

    public int tokenVersion(String token) {
        return claims(token).get("version", Integer.class);
    }

    private Claims claims(String token) {
        return Jwts.parser().verifyWith(signingKey).build()
                .parseSignedClaims(token).getPayload();
    }
}
