package ro.tpjad.reports.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

// The two services the reports depend on
@Configuration
public class RestClientConfig {

    @Bean
    public RestClient gradesServiceClient(RestClient.Builder builder,
                                          @Value("${app.grades-service.url}") String url) {
        return builder.baseUrl(url).build();
    }

    @Bean
    public RestClient authServiceClient(RestClient.Builder builder,
                                        @Value("${app.auth-service.url}") String url) {
        return builder.baseUrl(url).build();
    }
}
