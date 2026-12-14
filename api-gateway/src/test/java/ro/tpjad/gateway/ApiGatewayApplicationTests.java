package ro.tpjad.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Smoke test proving the gateway starts and the route definitions parse
@SpringBootTest
class ApiGatewayApplicationTests {

    // Fails if a route definition or filter cannot be built
    @Test
    void contextLoads() {
    }
}
