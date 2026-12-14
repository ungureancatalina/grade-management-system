package ro.tpjad.auth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Proves the skeleton starts. Team member 2 adds the tests for the accounts,
// the password hashing and the token next to this one.
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("AuthServiceApplication")
class AuthServiceApplicationTests {

    @Test
    @DisplayName("the application context loads")
    void contextLoads() {
    }
}
