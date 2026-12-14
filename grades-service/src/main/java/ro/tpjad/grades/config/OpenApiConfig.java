package ro.tpjad.grades.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Describes the service in the OpenAPI document that Swagger UI renders.
 *
 * <p>Springdoc discovers the controllers on its own; this bean only adds the
 * title, the version and the list of servers, so the page is self explanatory
 * when it is shown during the project presentation.</p>
 */
@Configuration
public class OpenApiConfig {

    /**
     * Builds the top level OpenAPI description of this service.
     *
     * @return the OpenAPI metadata picked up by springdoc
     */
    @Bean
    public OpenAPI gradesServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Grades Service API")
                        .version("1.0.0")
                        .description("""
                                Students, subjects and grades. This service owns the PostgreSQL
                                database; the reports service and the gateway reach the data only
                                through the endpoints documented on this page.""")
                        .contact(new Contact().name("TPJAD team G4"))
                        .license(new License().name("Academic use")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Direct access"),
                        new Server().url("http://localhost:8080").description("Through the API gateway")));
    }
}
