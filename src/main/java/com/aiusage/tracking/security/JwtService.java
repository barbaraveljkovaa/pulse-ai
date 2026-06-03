package com.aiusage.tracking.security;

import com.aiusage.tracking.config.AppProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final AppProperties appProperties;
    private final SecretKey secretKey;

    public JwtService(AppProperties appProperties) {
        this.appProperties = appProperties;
        String secret = appProperties.jwt().secret();
        if (secret == null || secret.length() < 32) {
            throw new IllegalStateException("app.jwt.secret must be at least 32 characters");
        }
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createAdminToken(UUID adminId, String email) {
        Instant now = Instant.now();
        Instant expiry = now.plus(appProperties.jwt().expiration());
        return Jwts.builder()
                .issuer(appProperties.jwt().issuer())
                .subject(adminId.toString())
                .claim("email", email)
                .claim("role", "ADMIN")
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(secretKey)
                .compact();
    }

    public Optional<AdminPrincipal> parseAdminToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(appProperties.jwt().issuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            if (!"ADMIN".equals(claims.get("role", String.class))) {
                return Optional.empty();
            }
            UUID adminId = UUID.fromString(claims.getSubject());
            String email = claims.get("email", String.class);
            return Optional.of(new AdminPrincipal(adminId, email));
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
