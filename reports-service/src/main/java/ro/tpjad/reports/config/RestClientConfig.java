package ro.tpjad.reports.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * HTTP client used to reach grades-service.
 *
 * <p>Ready to inject; the base URL comes from {@code app.grades-service.url},
 * which docker-compose sets to the service name inside the Docker network and
 * which defaults to localhost when the services run from the IDE.</p>
 */
@Configuration
public class RestClientConfig {

    private final String gradesServiceUrl;

    /**
     * Reads the address of grades-service from configuration.
     *
     * @param gradesServiceUrl base URL, without a trailing slash
     */
    public RestClientConfig(@Value("${app.grades-service.url}") String gradesServiceUrl) {
        this.gradesServiceUrl = gradesServiceUrl;
    }

    /**
     * Builds the client every service class of this module should use.
     *
     * @param builder builder pre configured by Spring Boot
     * @return a client already pointed at grades-service
     */
    @Bean
    public RestClient gradesServiceClient(RestClient.Builder builder) {
        return builder.baseUrl(gradesServiceUrl).build();
    }
}
