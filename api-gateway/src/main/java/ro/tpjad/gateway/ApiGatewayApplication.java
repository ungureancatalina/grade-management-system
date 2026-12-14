package ro.tpjad.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Entry point of the API gateway
@SpringBootApplication
public class ApiGatewayApplication {

    // Boots the Spring context and starts Netty on port 8080
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
