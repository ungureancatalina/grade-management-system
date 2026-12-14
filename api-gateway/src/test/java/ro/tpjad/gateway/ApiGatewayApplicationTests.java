package ro.tpjad.gateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test proving the gateway starts and the route definitions parse.
 *
 * <p>TODO team member 3: add routing tests with {@code WebTestClient} and a
 * stub backend.</p>
 */
@SpringBootTest
class ApiGatewayApplicationTests {

    /** Fails if a route definition or filter cannot be built. */
    @Test
    void contextLoads() {
    }
}
