package ro.tpjad.grades;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Smoke test: proves that the Spring context starts, that every bean can be
 * wired and that the JPA mappings are consistent with the schema.
 */
@SpringBootTest
@ActiveProfiles("test")
class GradesServiceApplicationTests {

    /** Fails if any bean definition or entity mapping is broken. */
    @Test
    void contextLoads() {
    }
}
