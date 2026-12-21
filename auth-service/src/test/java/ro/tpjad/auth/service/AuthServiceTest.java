package ro.tpjad.auth.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import ro.tpjad.auth.client.GradesClient;
import ro.tpjad.auth.dto.LoginRequest;
import ro.tpjad.auth.dto.UserResponse;
import ro.tpjad.auth.entity.Role;
import ro.tpjad.auth.entity.User;
import ro.tpjad.auth.repository.RevokedTokenRepository;
import ro.tpjad.auth.repository.UserRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Exercises credential checks independently of the web layer and database
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService")
class AuthServiceTest {

    private static final String HASH = new BCryptPasswordEncoder().encode("Student123");

    @Mock
    private UserRepository users;

    @Mock
    private RevokedTokenRepository revokedTokens;

    @Mock
    private JwtService jwtService;

    @Mock
    private GradesClient gradesClient;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("a matching BCrypt password returns the signed-in student's identity and token")
    void validLogin() {
        User user = student();
        when(users.findByUsername("maria")).thenReturn(Optional.of(user));
        Instant expiry = Instant.now().plusSeconds(900);
        when(jwtService.issue(user)).thenReturn(new JwtService.IssuedToken("token", expiry));

        UserResponse response = authService.login(new LoginRequest(" Maria ", "Student123"));

        assertThat(response).isEqualTo(new UserResponse(4L, "maria", "Maria Ionescu",
                Role.STUDENT, 3L, "token", expiry));
    }

    @Test
    @DisplayName("a wrong password does not issue a token")
    void wrongPassword() {
        when(users.findByUsername("maria")).thenReturn(Optional.of(student()));
        assertInvalidLogin("maria", "incorrect");
    }

    @Test
    @DisplayName("an unknown username produces the same login error")
    void unknownUsername() {
        when(users.findByUsername("missing")).thenReturn(Optional.empty());
        assertInvalidLogin("missing", "Student123");
    }

    @Test
    @DisplayName("a disabled user cannot log in with the right password")
    void disabledUser() {
        User user = student();
        user.setEnabled(false);
        when(users.findByUsername("maria")).thenReturn(Optional.of(user));

        assertInvalidLogin("maria", "Student123");
    }

    @Test
    @DisplayName("disabling a user ends access for an already issued token")
    void disabledAfterLogin() {
        User user = student();
        user.setEnabled(false);
        when(users.findById(4L)).thenReturn(Optional.of(user));
        assertSessionRejected(3L);
    }

    @Test
    @DisplayName("a token cannot follow the account to a different student")
    void studentIdChanged() {
        when(users.findById(4L)).thenReturn(Optional.of(student()));
        assertSessionRejected(7L);
    }

    private void assertInvalidLogin(String username, String password) {
        assertThatThrownBy(() -> authService.login(new LoginRequest(username, password)))
                .isInstanceOfSatisfying(ResponseStatusException.class, error -> {
                    assertThat(error.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
                    assertThat(error.getReason()).isEqualTo("Invalid username or password");
                });
        verifyNoInteractions(jwtService);
    }

    private void assertSessionRejected(long studentId) {
        when(jwtService.verify("Bearer token")).thenReturn(new JwtService.TokenDetails(
                UUID.randomUUID(), 4L, "maria", Role.STUDENT, studentId, Instant.now().plusSeconds(900)));
        assertThatThrownBy(() -> authService.me("Bearer token"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    private static User student() {
        User user = new User("maria", HASH, "Maria Ionescu", Role.STUDENT, 3L);
        ReflectionTestUtils.setField(user, "id", 4L);
        return user;
    }
}
