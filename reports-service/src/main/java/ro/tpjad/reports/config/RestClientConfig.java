package ro.tpjad.reports.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

// HTTP client used to reach grades-service
@Configuration
public class RestClientConfig {

    private final String gradesServiceUrl;

    // Reads the address of grades-service from configuration
    public RestClientConfig(@Value("${app.grades-service.url}") String gradesServiceUrl) {
        this.gradesServiceUrl = gradesServiceUrl;
    }

    // Builds the client every service class of this module should use
    @Bean
    public RestClient gradesServiceClient(RestClient.Builder builder) {
        return builder.baseUrl(gradesServiceUrl).build();
    }
}
