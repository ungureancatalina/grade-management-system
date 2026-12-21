package ro.tpjad.auth.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.client.AutoConfigureMockRestServiceServer;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ro.tpjad.auth.dto.LoginRequest;
import ro.tpjad.auth.dto.UserRequest;
import ro.tpjad.auth.entity.RevokedToken;
import ro.tpjad.auth.entity.Role;
import ro.tpjad.auth.entity.User;
import ro.tpjad.auth.repository.RevokedTokenRepository;
import ro.tpjad.auth.repository.UserRepository;
import ro.tpjad.auth.service.JwtService;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Run the real migration on a separate H2 database and replace only the remote service
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_integration;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate",
        "app.grades-service.url=http://grades-service:8081"
})
@ActiveProfiles("test")
@AutoConfigureMockMvc
@AutoConfigureMockRestServiceServer
@Transactional
@DisplayName("AuthController")
class AuthControllerTest {

    private static final String LOGIN = "/api/auth/login";
    private static final String LOGOUT = "/api/auth/logout";
    private static final String ME = "/api/auth/me";
    private static final String USERS = "/api/auth/users";
    private static final UserRequest TEACHER = new UserRequest(
            "NewTeacher", "Password123", "Ana Radu", Role.TEACHER, null);
    private static final UserRequest STUDENT = new UserRequest(
            "newstudent", "Password123", "Ana Pop", Role.STUDENT, 6L);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MockRestServiceServer gradesService;

    @Autowired
    private UserRepository users;

    @Autowired
    private RevokedTokenRepository revokedTokens;

    @Autowired
    private JwtService jwtService;

    @Test
    @DisplayName("Swagger documents the login as public and protects account operations with a JWT")
    void openApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/auth/me'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/logout'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/users'].post.security[0].bearerAuth").isArray());
    }

    @Test
    @DisplayName("an unknown route returns 404 and the wrong HTTP method returns 405")
    void routingErrors() throws Exception {
        mockMvc.perform(get("/api/auth/ping"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.path").value("/api/auth/ping"))
                .andExpect(jsonPath("$.status").value(404));
        mockMvc.perform(get(LOGIN))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW, "POST"))
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    @DisplayName("the seeded teacher logs in and restores the session with GET /me")
    void loginAndRestore() throws Exception {
        JsonNode login = login("teacher", "Teacher123");
        assertThat(login.get("studentId").isNull()).isTrue();
        assertThat(login.get("role").asText()).isEqualTo("TEACHER");

        mockMvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, "Bearer " + login.get("token").asText()))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CACHE_CONTROL, "no-store"))
                .andExpect(jsonPath("$.id").value(login.get("id").asLong()))
                .andExpect(jsonPath("$.username").value("teacher"))
                .andExpect(jsonPath("$.displayName").value("Ioan Badarinza"))
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andExpect(jsonPath("$.expiresAt").value(login.get("expiresAt").asText()))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @ParameterizedTest
    @CsvSource({
            "catalina, Catalina Ungurean, 1",
            "andrei, Andrei Popescu, 2",
            "maria, Maria Ionescu, 3",
            "radu, Radu Dumitru, 4",
            "elena, Elena Marin, 5"
    })
    @DisplayName("the seeded BCrypt passwords match and each student gets the correct student id")
    void demoStudent(String username, String fullName, long studentId) throws Exception {
        JsonNode login = login(username, "Student123");
        assertThat(login.get("displayName").asText()).isEqualTo(fullName);
        assertThat(login.get("role").asText()).isEqualTo("STUDENT");
        assertThat(login.get("studentId").asLong()).isEqualTo(studentId);

        mockMvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, "Bearer " + login.get("token").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(studentId))
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    @DisplayName("bad credentials return a readable 401")
    void loginFailure() throws Exception {
        mockMvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("teacher", "wrong"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Unauthorized"))
                .andExpect(jsonPath("$.message").value("Invalid username or password"))
                .andExpect(jsonPath("$.path").value(LOGIN))
                .andExpect(jsonPath("$.token").doesNotExist());
    }

    @Test
    @DisplayName("missing credentials return field errors")
    void invalidLoginRequest() throws Exception {
        mockMvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    @DisplayName("all protected endpoints require a token")
    void unauthorized() throws Exception {
        mockMvc.perform(get(ME)).andExpect(status().isUnauthorized());
        mockMvc.perform(post(LOGOUT)).andExpect(status().isUnauthorized());
        mockMvc.perform(post(USERS).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TEACHER)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("logout persists the revocation, clears expired entries and leaves other sessions active")
    void logout() throws Exception {
        String token = teacherToken();
        String otherToken = teacherToken();
        UUID expired = UUID.randomUUID();
        revokedTokens.save(new RevokedToken(expired, Instant.now().minusSeconds(1)));

        mockMvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        assertThat(revokedTokens.existsById(jwtService.verify(token).id())).isTrue();
        assertThat(revokedTokens.existsById(expired)).isFalse();
        mockMvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isUnauthorized());
        mockMvc.perform(post(LOGOUT).header(HttpHeaders.AUTHORIZATION, token)).andExpect(status().isUnauthorized());
        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(TEACHER)))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get(ME).header(HttpHeaders.AUTHORIZATION, otherToken)).andExpect(status().isOk());
    }

    @Test
    @DisplayName("students cannot create accounts")
    void forbidden() throws Exception {
        String token = "Bearer " + login("maria", "Student123").get("token").asText();

        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, token)
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(TEACHER)))
                .andExpect(status().isForbidden());

        assertThat(users.existsByUsername("newteacher")).isFalse();
    }

    @Test
    @DisplayName("a teacher creates another teacher with a BCrypt password")
    void createTeacher() throws Exception {
        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(TEACHER)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("newteacher"))
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.token").doesNotExist());

        User saved = users.findByUsername("newteacher").orElseThrow();
        assertThat(saved.getStudentId()).isNull();
        assertThat(saved.getPasswordHash()).isNotEqualTo(TEACHER.password());
        assertThat(new BCryptPasswordEncoder().matches(TEACHER.password(), saved.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("a teacher creates a student only after checking the id with grades-service")
    void createStudent() throws Exception {
        gradesService.expect(requestTo("http://grades-service:8081/api/students/6"))
                .andRespond(withSuccess());

        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(STUDENT)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.studentId").value(6))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        gradesService.verify();
        assertThat(login("newstudent", "Password123").get("studentId").asLong()).isEqualTo(6L);
    }

    @Test
    @DisplayName("an unknown student id returns 404 without creating a user")
    void unknownStudent() throws Exception {
        gradesService.expect(requestTo("http://grades-service:8081/api/students/6"))
                .andRespond(withResourceNotFound());

        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(STUDENT)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with id 6 was not found"));

        assertThat(users.existsByUsername("newstudent")).isFalse();
    }

    @Test
    @DisplayName("account creation fails safely if grades-service cannot confirm the id")
    void gradesUnavailable() throws Exception {
        gradesService.expect(requestTo("http://grades-service:8081/api/students/6"))
                .andRespond(withServerError());

        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(STUDENT)))
                .andExpect(status().isServiceUnavailable());

        assertThat(users.existsByUsername("newstudent")).isFalse();
    }

    @Test
    @DisplayName("case variants of an existing username return 409")
    void duplicateUsername() throws Exception {
        UserRequest duplicate = new UserRequest("TEACHER", "Password123", "New Teacher", Role.TEACHER, null);

        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(duplicate)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("invalid account details produce field errors")
    void invalidUser() throws Exception {
        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"username":"bad name","password":"short","studentId":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.fullName").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists())
                .andExpect(jsonPath("$.fieldErrors.role").exists())
                .andExpect(jsonPath("$.fieldErrors.studentId").exists());
    }

    @Test
    @DisplayName("a password over 72 UTF-8 bytes is rejected even when it fits the character limit")
    void passwordTooLong() throws Exception {
        UserRequest request = new UserRequest("alex", "ă".repeat(37), "Alex Marin", Role.TEACHER, null);
        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Password must be at most 72 UTF-8 bytes"));
        assertThat(users.existsByUsername("alex")).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "\"role\":\"STUDENT\"",
            "\"role\":\"TEACHER\",\"studentId\":5",
            "\"role\":\"ADMIN\"",
            "\"role\":0",
            "\"role\":\"STUDENT\",\"studentId\":1.5"
    })
    @DisplayName("rejects unknown roles, malformed ids and inconsistent role and student id pairs")
    void invalidRole(String fields) throws Exception {
        String body = """
                {"username":"alex","password":"Password123","fullName":"Alex Marin",%s}
                """.formatted(fields);

        mockMvc.perform(post(USERS).header(HttpHeaders.AUTHORIZATION, teacherToken())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        assertThat(users.existsByUsername("alex")).isFalse();
    }

    private String teacherToken() throws Exception {
        return "Bearer " + login("teacher", "Teacher123").get("token").asText();
    }

    private JsonNode login(String username, String password) throws Exception {
        String body = mockMvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(username, password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(body);
    }
}
