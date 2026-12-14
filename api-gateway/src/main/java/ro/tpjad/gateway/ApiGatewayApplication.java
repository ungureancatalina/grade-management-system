package ro.tpjad.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the API gateway.
 *
 * <p>The browser talks to this process only, on port 8080. Spring Cloud Gateway
 * forwards each request to grades-service or to reports-service according to
 * the routes declared in {@code application.yml}, which also removes every
 * cross origin problem from the front end.</p>
 */
@SpringBootApplication
public class ApiGatewayApplication {

    /**
     * Boots the Spring context and starts Netty on port 8080.
     *
     * @param args standard command line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
