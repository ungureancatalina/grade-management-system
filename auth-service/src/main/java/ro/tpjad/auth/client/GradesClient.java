package ro.tpjad.auth.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

// Checks student ids without connecting to the grades database
@Component
public class GradesClient {

    private final RestClient client;

    public GradesClient(RestClient.Builder builder, @Value("${app.grades-service.url}") String url) {
        this.client = builder.baseUrl(url).build();
    }

    public void requireStudent(Long id) {
        try {
            client.get().uri("/api/students/{id}", id).retrieve().toBodilessEntity();
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student with id " + id + " was not found");
        } catch (RestClientException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to check the student id. The grades service is unavailable.");
        }
    }
}
