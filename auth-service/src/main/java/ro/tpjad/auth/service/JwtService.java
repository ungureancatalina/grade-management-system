package ro.tpjad.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ro.tpjad.auth.entity.Role;
import ro.tpjad.auth.entity.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

// Issues and verifies the signed bearer token used by the other services
@Service
public class JwtService {

    private static final String ISSUER = "auth-service";

    private final SecretKey key;
    private final JwtParser parser;
    private final int expirationMinutes;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.expiration-minutes}") int expirationMinutes) {
        if (expirationMinutes <= 0) {
            throw new IllegalArgumentException("JWT_EXPIRATION_MINUTES must be positive");
        }
        this.expirationMinutes = expirationMinutes;
        this.key = secret.isEmpty()
                ? Jwts.SIG.HS256.key().build()
                : Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
        this.parser = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(ISSUER)
                .sig().clear().add(Jwts.SIG.HS256).and()
                .build();
    }

    // JWT dates use seconds, so the browser receives exactly the same expiry
    public IssuedToken issue(User user) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiresAt = now.plus(expirationMinutes, ChronoUnit.MINUTES);
        String token = Jwts.builder()
                .issuer(ISSUER)
                .subject(user.getUsername())
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .claim("userId", user.getId())
                .claim("username", user.getUsername())
                .claim("role", user.getRole().name())
                .claim("studentId", user.getStudentId())
                .signWith(key, Jwts.SIG.HS256)
                .compact();
        return new IssuedToken(token, expiresAt);
    }

    // JJWT checks the signature, issuer and expiry before we read the claims
    public TokenDetails verify(String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            throw invalidToken();
        }
        try {
            Claims claims = parser.parseSignedClaims(authorization.substring(7)).getPayload();
            String username = claims.get("username", String.class);
            Long userId = claims.get("userId", Long.class);
            String role = claims.get("role", String.class);
            Long studentId = claims.get("studentId", Long.class);
            Instant now = Instant.now();
            if (username == null || !username.equals(claims.getSubject()) || userId == null
                    || role == null || claims.getId() == null || claims.getIssuedAt() == null
                    || claims.getIssuedAt().toInstant().isAfter(now) || claims.getExpiration() == null
                    || !claims.getExpiration().toInstant().isAfter(now)) {
                throw invalidToken();
            }
            return new TokenDetails(UUID.fromString(claims.getId()), userId, username,
                    Role.valueOf(role), studentId, claims.getExpiration().toInstant());
        } catch (JwtException | IllegalArgumentException exception) {
            throw invalidToken();
        }
    }

    static ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Invalid or expired session. Please log in again.");
    }

    public record IssuedToken(String value, Instant expiresAt) {
    }

    public record TokenDetails(UUID id, Long userId, String username, Role role,
                               Long studentId, Instant expiresAt) {
    }
}
