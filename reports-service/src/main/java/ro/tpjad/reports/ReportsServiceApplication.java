package ro.tpjad.reports;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the reports microservice.
 *
 * <p>This module holds no database of its own. It asks grades-service for the
 * raw grades over HTTP and turns them into averages, rankings and statistics,
 * which is the second half of the distributed architecture.</p>
 */
@SpringBootApplication
public class ReportsServiceApplication {

    /**
     * Boots the Spring context and starts the embedded Tomcat on port 8082.
     *
     * @param args standard command line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(ReportsServiceApplication.class, args);
    }
}
