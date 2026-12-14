package ro.tpjad.reports;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point of the reports microservice
@SpringBootApplication
public class ReportsServiceApplication {

    // Boots the Spring context and starts the embedded Tomcat on port 8082
    public static void main(String[] args) {
        SpringApplication.run(ReportsServiceApplication.class, args);
    }
}
