package ro.tpjad.reports.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import ro.tpjad.reports.dto.GradeView;

import java.util.List;

/**
 * Thin wrapper over the REST API of grades-service.
 *
 * <p>This is the seam where the application becomes distributed: every method
 * here is a real HTTP call to another process. The two calls already wired up
 * are enough to build every report; add more only if a new endpoint appears on
 * the other side.</p>
 */
@Component
public class GradesClient {

    private final RestClient client;

    /**
     * Receives the client configured in
     * {@link ro.tpjad.reports.config.RestClientConfig}.
     *
     * @param gradesServiceClient client already pointed at grades-service
     */
    public GradesClient(RestClient gradesServiceClient) {
        this.client = gradesServiceClient;
    }

    /**
     * Fetches every grade in the system.
     *
     * @return the full list as returned by {@code GET /api/grades}
     */
    public List<GradeView> findAllGrades() {
        return client.get()
                .uri("/api/grades")
                .retrieve()
                .body(new ParameterizedTypeReference<List<GradeView>>() {
                });
    }

    /**
     * Fetches the grades of one student.
     *
     * @param studentId identifier of the student
     * @return that student's grades as returned by {@code GET /api/grades?studentId=}
     */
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
