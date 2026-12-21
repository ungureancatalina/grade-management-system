package ro.tpjad.reports.client;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import ro.tpjad.reports.dto.GradeView;

import java.util.List;

// The mark and its student, subject and credits all come in one payload.
@Component
public class GradesClient {

    private final RestClient client;

    // Receives the client configured in ro.tpjad.reports.config.RestClientConfig
    public GradesClient(RestClient gradesServiceClient) {
        this.client = gradesServiceClient;
    }

    // Fetches every grade in the system
    public List<GradeView> findAllGrades() {
        return readGrades(client.get().uri("/api/grades").retrieve());
    }

    // Fetches the grades of one student
    public List<GradeView> findGradesOfStudent(Long studentId) {
        return readGrades(client.get().uri("/api/grades?studentId={id}", studentId)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Student with id " + studentId + " was not found");
                }));
    }

    // The filter also checks that the subject exists, even when it has no marks
    public List<GradeView> findGradesOfSubject(Long subjectId) {
        return readGrades(client.get().uri("/api/grades?subjectId={id}", subjectId)
                .retrieve()
                .onStatus(status -> status.value() == 404, (request, response) -> {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Subject with id " + subjectId + " was not found");
                }));
    }

    // A valid empty list is different from a missing response body
    private List<GradeView> readGrades(RestClient.ResponseSpec response) {
        List<GradeView> grades = response.body(new ParameterizedTypeReference<>() {});
        if (grades == null) {
            throw new RestClientException("Missing grades response");
        }
        return grades;
    }
}
