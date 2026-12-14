package ro.tpjad.grades;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point of the grades microservice
@SpringBootApplication
public class GradesServiceApplication {

    // Boots the Spring context and starts the embedded Tomcat on port 8081
    public static void main(String[] args) {
        SpringApplication.run(GradesServiceApplication.class, args);
    }
}
