package ro.tpjad.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Proves the application starts with the in-memory test database
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("AuthServiceApplication")
class AuthServiceApplicationTests {

    @Test
    @DisplayName("the application context loads")
    void contextLoads() {
    }
}
