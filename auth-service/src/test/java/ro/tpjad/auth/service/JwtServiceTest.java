package ro.tpjad.auth.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import ro.tpjad.auth.entity.Role;
import ro.tpjad.auth.entity.User;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Verifies the token contract consumed by the gateway
@DisplayName("JwtService")
class JwtServiceTest {

    private final SecretKey key = Jwts.SIG.HS256.key().build();
    private final String secret = Base64.getEncoder().encodeToString(key.getEncoded());
    private final JwtService jwtService = new JwtService(secret, 15);

    @Test
    @DisplayName("signs a student identity, unique token id and the configured lifetime")
    void studentClaims() {
        User user = new User("maria", "hash", "Maria Ionescu", Role.STUDENT, 3L);
        ReflectionTestUtils.setField(user, "id", 4L);

        JwtService.IssuedToken token = jwtService.issue(user);
        var signed = Jwts.parser().verifyWith(key).build().parseSignedClaims(token.value());
        Claims claims = signed.getPayload();

        assertThat(signed.getHeader().getAlgorithm()).isEqualTo("HS256");
        assertThat(claims.getIssuer()).isEqualTo("auth-service");
        assertThat(claims.getSubject()).isEqualTo("maria");
        assertThat(claims.get("username")).isEqualTo("maria");
        assertThat(claims.get("userId", Long.class)).isEqualTo(4L);
        assertThat(claims.get("role")).isEqualTo("STUDENT");
        assertThat(claims.get("studentId", Long.class)).isEqualTo(3L);
        assertThat(claims.getIssuedAt().toInstant().plusSeconds(900)).isEqualTo(token.expiresAt());
        assertThat(claims.getExpiration().toInstant()).isEqualTo(token.expiresAt());
        assertThat(claims).doesNotContainKeys("password", "passwordHash");

        JwtService.TokenDetails verified = jwtService.verify("Bearer " + token.value());
        assertThat(verified.id()).isEqualTo(UUID.fromString(claims.getId()));
        assertThat(jwtService.verify("Bearer " + jwtService.issue(user).value()).id())
                .isNotEqualTo(verified.id());
    }

    @Test
    @DisplayName("a teacher token omits studentId and verifies with the same configured key after restart")
    void teacherClaims() {
        User user = new User("teacher", "hash", "Ioan Badarinza", Role.TEACHER, null);
        ReflectionTestUtils.setField(user, "id", 1L);

        String token = jwtService.issue(user).value();
        Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();

        assertThat(claims).doesNotContainKey("studentId");
        assertThat(new JwtService(secret, 15).verify("Bearer " + token).role()).isEqualTo(Role.TEACHER);
    }

    @Test
    @DisplayName("rejects a correctly signed but expired token")
    void expired() {
        assertUnauthorized("Bearer " + signedToken(Instant.now().minusSeconds(1)));
    }

    @Test
    @DisplayName("rejects a token without an expiration")
    void missingExpiration() {
        assertUnauthorized("Bearer " + signedToken(null));
    }

    @Test
    @DisplayName("rejects a token signed with a different key")
    void differentKey() {
        User user = new User("teacher", "hash", "Ioan Badarinza", Role.TEACHER, null);
        ReflectionTestUtils.setField(user, "id", 1L);
        String token = new JwtService("", 15).issue(user).value();

        assertUnauthorized("Bearer " + token);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Basic abc", "Bearer ", "Bearer invalid.token.value"})
    @DisplayName("rejects a missing or malformed bearer token")
    void invalidAuthorization(String authorization) {
        assertUnauthorized(authorization);
    }

    @Test
    @DisplayName("rejects invalid signing settings at startup")
    void invalidSettings() {
        assertThatThrownBy(() -> new JwtService(secret, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new JwtService("YWJjZA==", 15))
                .isInstanceOf(io.jsonwebtoken.security.WeakKeyException.class);
    }

    private String signedToken(Instant expiration) {
        return Jwts.builder().issuer("auth-service").subject("teacher").id(UUID.randomUUID().toString())
                .issuedAt(Date.from(Instant.now().minusSeconds(300)))
                .expiration(expiration == null ? null : Date.from(expiration))
                .claim("userId", 1L).claim("username", "teacher").claim("role", "TEACHER")
                .signWith(key, Jwts.SIG.HS256).compact();
    }

    private void assertUnauthorized(String authorization) {
        assertThatThrownBy(() -> jwtService.verify(authorization))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }
}
