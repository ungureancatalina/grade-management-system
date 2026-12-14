package ro.tpjad.auth.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

// Describes the service in the OpenAPI document that Swagger UI renders
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI authServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Auth Service API")
                        .version("1.0.0")
                        .description("Accounts, roles and the login token for the Grade Management System"))
                .servers(List.of(
                        new Server().url("http://localhost:8083").description("The service itself"),
                        new Server().url("http://localhost:8080").description("Through the gateway")));
    }
}
