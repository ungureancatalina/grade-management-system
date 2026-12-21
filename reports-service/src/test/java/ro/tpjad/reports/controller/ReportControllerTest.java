package ro.tpjad.reports.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;

import java.io.IOException;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Exercise the controller, service and both HTTP clients without starting other services
@SpringBootTest(properties = {
        "app.grades-service.url=http://grades.test",
        "app.auth-service.url=http://auth.test"
})
@AutoConfigureMockMvc
@DisplayName("ReportController")
class ReportControllerTest {

    private static final String ME = "http://auth.test/api/auth/me";
    private static final String GRADES = "http://grades.test/api/grades";
    private static final String TOKEN = "Bearer test-token";
    private static final String TEACHER = """
            {"id":1,"username":"teacher","displayName":"Ioan Badarinza","role":"TEACHER","studentId":null}
            """;
    private static final String STUDENT = """
            {"id":5,"username":"radu","displayName":"Radu Dumitru","role":"STUDENT","studentId":4}
            """;
    private static final String MARKS = """
            [
              {"studentId":4,"studentName":"Radu Dumitru","subjectId":5,"credits":5,"value":4,"passing":false},
              {"studentId":5,"studentName":"Elena Marin","subjectId":5,"credits":5,"value":9,"passing":true}
            ]
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MockRestServiceServer server;

    @AfterEach
    void verifyRequests() {
        server.verify();
        server.reset();
    }

    @Test
    @DisplayName("a teacher can see another person's average")
    void teacherReadsStudentReport() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES)).andRespond(withSuccess(MARKS, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/reports/students/5/average").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(5))
                .andExpect(jsonPath("$.simpleAverage").value(9))
                .andExpect(jsonPath("$.weightedAverage").value(9))
                .andExpect(jsonPath("$.position").value(1));
    }

    @Test
    @DisplayName("a student's own report gives their position without other students' details")
    void studentReadsOwnReport() throws Exception {
        signedInAs(STUDENT);
        server.expect(requestTo(GRADES)).andRespond(withSuccess(MARKS, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/reports/students/4/average").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(4))
                .andExpect(jsonPath("$.position").value(2))
                .andExpect(jsonPath("$.earnedCredits").value(0))
                .andExpect(jsonPath("$.totalCredits").value(5))
                .andExpect(jsonPath("$.ranking").doesNotExist())
                .andExpect(content().string(not(containsString("Elena Marin"))));
    }

    @Test
    @DisplayName("subject statistics use the grades-service subject filter")
    void subjectStatistics() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES + "?subjectId=5")).andRespond(withSuccess(MARKS, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/reports/subjects/5/statistics").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.average").value(6.5))
                .andExpect(jsonPath("$.lowest").value(4))
                .andExpect(jsonPath("$.highest").value(9))
                .andExpect(jsonPath("$.passRate").value(50));
    }

    @Test
    @DisplayName("a subject's distribution includes all ten marks")
    void distribution() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES + "?subjectId=5")).andRespond(withSuccess(MARKS, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/reports/subjects/5/distribution").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[3].value").value(4))
                .andExpect(jsonPath("$[3].count").value(1))
                .andExpect(jsonPath("$[8].count").value(1))
                .andExpect(jsonPath("$[9].count").value(0));
    }

    @Test
    @DisplayName("a teacher gets the ranking with names and positions")
    void ranking() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES)).andRespond(withSuccess(MARKS, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/reports/ranking").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Elena Marin"))
                .andExpect(jsonPath("$[0].weightedAverage").value(9))
                .andExpect(jsonPath("$[1].position").value(2));
    }

    @Test
    @DisplayName("the overview includes totals and the top student")
    void overview() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES)).andRespond(withSuccess(MARKS, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/reports/overview").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalGrades").value(2))
                .andExpect(jsonPath("$.gradedStudents").value(2))
                .andExpect(jsonPath("$.subjectsCovered").value(1))
                .andExpect(jsonPath("$.topStudent.studentId").value(5));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/ranking", "/overview", "/subjects/5/statistics", "/subjects/5/distribution",
            "/students/5/average"})
    @DisplayName("students cannot read a class report or someone else's marks")
    void studentDenied(String path) throws Exception {
        signedInAs(STUDENT);

        mockMvc.perform(get("/api/reports" + path).header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.path").value("/api/reports" + path));
    }

    @Test
    @DisplayName("a missing token is rejected before making any HTTP calls")
    void missingAuthorization() throws Exception {
        mockMvc.perform(get("/api/reports/overview"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.error").value("Unauthorized"));
    }

    @Test
    @DisplayName("a revoked token rejected by auth-service gives 401")
    void revokedToken() throws Exception {
        server.expect(requestTo(ME)).andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        mockMvc.perform(get("/api/reports/ranking").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("reports cannot be accessed if auth-service is unavailable")
    void unavailableAuthService() throws Exception {
        server.expect(requestTo(ME)).andRespond(withServerError());

        mockMvc.perform(get("/api/reports/overview").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value(containsString("authentication service")));
    }

    @Test
    @DisplayName("a failed grades-service connection gives 503 with a readable message")
    void unavailableGradesService() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES)).andRespond(withException(new IOException("Connection refused")));

        mockMvc.perform(get("/api/reports/ranking").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value(containsString("grades service")))
                .andExpect(jsonPath("$.path").value("/api/reports/ranking"));
    }

    @Test
    @DisplayName("a missing student gives 404 instead of a report with no grades")
    void unknownStudent() throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES)).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
        server.expect(requestTo(GRADES + "?studentId=99")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/reports/students/99/average").header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Student with id 99 was not found"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/statistics", "/distribution"})
    @DisplayName("an unknown subject gives 404 on both subject reports")
    void unknownSubject(String path) throws Exception {
        signedInAs(TEACHER);
        server.expect(requestTo(GRADES + "?subjectId=99")).andRespond(withStatus(HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/reports/subjects/99" + path).header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Subject with id 99 was not found"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/students/0/average", "/subjects/-1/statistics", "/subjects/abc/distribution"})
    @DisplayName("invalid identifiers give 400 with a field error")
    void invalidId(String path) throws Exception {
        mockMvc.perform(get("/api/reports" + path).header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.id").exists());
    }

    @Test
    @DisplayName("the old ping route is gone and Actuator still answers")
    void health() throws Exception {
        mockMvc.perform(get("/api/reports/ping"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("reports are read only")
    void unsupportedMethod() throws Exception {
        mockMvc.perform(post("/api/reports/overview"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.path").value("/api/reports/overview"));
    }

    @Test
    @DisplayName("OpenAPI describes all five secured endpoints and the Bearer scheme")
    void openApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths.length()").value(5))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/reports/ranking'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/reports/ranking'].get.responses['403']").exists())
                .andExpect(jsonPath("$.paths['/api/reports/students/{id}/average'].get.responses['404']").exists());
    }

    private void signedInAs(String user) {
        server.expect(requestTo(ME)).andExpect(header(HttpHeaders.AUTHORIZATION, TOKEN))
                .andRespond(withSuccess(user, MediaType.APPLICATION_JSON));
    }

    // Both clients use the same mock transport, so unexpected requests fail the test
    @TestConfiguration
    static class TestClients {
        private final RestClient.Builder builder = RestClient.builder();
        private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        @Bean
        RestClient.Builder restClientBuilder() {
            return builder;
        }

        @Bean
        MockRestServiceServer server() {
            return server;
        }
    }
}
