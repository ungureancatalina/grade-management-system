package ro.tpjad.grades;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the grades microservice.
 *
 * <p>This service owns the whole persistence layer of the system: it is the only
 * module that holds a connection to PostgreSQL. The other two modules
 * (reports-service and api-gateway) reach the data exclusively through the REST
 * API published here, which is what makes the application distributed.</p>
 */
@SpringBootApplication
public class GradesServiceApplication {

    /**
     * Boots the Spring context and starts the embedded Tomcat on port 8081.
     *
     * @param args standard command line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(GradesServiceApplication.class, args);
    }
}
