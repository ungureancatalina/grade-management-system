package ro.tpjad.auth.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ro.tpjad.auth.client.GradesClient;
import ro.tpjad.auth.dto.LoginRequest;
import ro.tpjad.auth.dto.UserRequest;
import ro.tpjad.auth.dto.UserResponse;
import ro.tpjad.auth.entity.RevokedToken;
import ro.tpjad.auth.entity.Role;
import ro.tpjad.auth.entity.User;
import ro.tpjad.auth.repository.RevokedTokenRepository;
import ro.tpjad.auth.repository.UserRepository;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

// Account creation, login and validation of the current session
@Service
public class AuthService {

    private final UserRepository users;
    private final RevokedTokenRepository revokedTokens;
    private final JwtService jwtService;
    private final GradesClient gradesClient;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder();
    private final String dummyHash = passwords.encode(UUID.randomUUID().toString());

    public AuthService(UserRepository users, RevokedTokenRepository revokedTokens,
                       JwtService jwtService, GradesClient gradesClient) {
        this.users = users;
        this.revokedTokens = revokedTokens;
        this.jwtService = jwtService;
        this.gradesClient = gradesClient;
    }

    // Run BCrypt even for an unknown username and use the same error in all three cases
    public UserResponse login(LoginRequest request) {
        User user = users.findByUsername(request.username().trim().toLowerCase(Locale.ROOT)).orElse(null);
        String hash = user == null ? dummyHash : user.getPasswordHash();
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72
                || !passwords.matches(request.password(), hash) || user == null || !user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }

        JwtService.IssuedToken token = jwtService.issue(user);
        return UserResponse.of(user, token.value(), token.expiresAt());
    }

    // The front end and reports-service use this check on the current bearer token
    public UserResponse me(String authorization) {
        JwtService.TokenDetails token = jwtService.verify(authorization);
        return UserResponse.of(currentUser(token), null, token.expiresAt());
    }

    // Revoke only this login and discard entries that no longer need checking
    @Transactional
    public void logout(String authorization) {
        JwtService.TokenDetails token = jwtService.verify(authorization);
        currentUser(token);
        revokedTokens.deleteExpired(Instant.now());
        revokedTokens.save(new RevokedToken(token.id(), token.expiresAt()));
    }

    // A student account must be linked to an existing student in grades-service
    public UserResponse create(String authorization, UserRequest request) {
        User teacher = currentUser(jwtService.verify(authorization));
        if (teacher.getRole() != Role.TEACHER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only teachers can create accounts");
        }
        if ((request.role() == Role.STUDENT) != (request.studentId() != null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "A student id is required for students and must be omitted for teachers");
        }
        // BCrypt limits the number of bytes, even for multibyte characters
        if (request.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Password must be at most 72 UTF-8 bytes");
        }

        String username = request.username().toLowerCase(Locale.ROOT);
        if (users.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "That username is already taken");
        }
        if (request.role() == Role.STUDENT) {
            gradesClient.requireStudent(request.studentId());
        }

        User saved = users.save(new User(username, passwords.encode(request.password()),
                request.fullName().trim(), request.role(), request.studentId()));
        return UserResponse.of(saved, null, null);
    }

    // A disabled or changed account must lose access even before the JWT expires
    private User currentUser(JwtService.TokenDetails token) {
        if (revokedTokens.existsById(token.id())) {
            throw JwtService.invalidToken();
        }
        return users.findById(token.userId())
                .filter(User::isEnabled)
                .filter(user -> user.getUsername().equals(token.username()))
                .filter(user -> user.getRole() == token.role())
                .filter(user -> Objects.equals(user.getStudentId(), token.studentId()))
                .orElseThrow(JwtService::invalidToken);
    }
}
