package ro.tpjad.reports.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Describes this service in the OpenAPI document rendered by Swagger UI
@Configuration
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP,
        scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {

    // Builds the top level OpenAPI description of the reports service
    @Bean
    public OpenAPI reportsServiceOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Reports Service API")
                .version("1.0.0")
                .description("Averages, rankings and statistics computed from grades-service data"));
    }
}
