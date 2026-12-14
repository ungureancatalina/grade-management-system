package ro.tpjad.reports.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ro.tpjad.reports.dto.GradeView;

import java.util.List;

// Thin wrapper over the REST API of grades-service.
// This is where the application becomes distributed: every method here is a real
// HTTP call to another process.
@Component
public class GradesClient {

    private final RestClient client;

    // Receives the client configured in ro.tpjad.reports.config.RestClientConfig
    public GradesClient(RestClient gradesServiceClient) {
        this.client = gradesServiceClient;
    }

    // Fetches every grade in the system
    public List<GradeView> findAllGrades() {
        return client.get()
                .uri("/api/grades")
                .retrieve()
                .body(new ParameterizedTypeReference<List<GradeView>>() {
                });
    }

    // Fetches the grades of one student
    public List<GradeView> findGradesOfStudent(Long studentId) {
        return client.get()
                .uri(uriBuilder -> uriBuilder.path("/api/grades")
                        .queryParam("studentId", studentId)
                        .build())
                .retrieve()
                .body(new ParameterizedTypeReference<List<GradeView>>() {
                });
    }
}
