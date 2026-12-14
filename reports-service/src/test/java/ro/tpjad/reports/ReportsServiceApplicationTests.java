package ro.tpjad.reports;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test proving the skeleton starts.
 *
 * <p>TODO team member 2: add tests for the report calculations, mocking
 * {@link ro.tpjad.reports.client.GradesClient} so no live grades-service is
 * needed.</p>
 */
@SpringBootTest
class ReportsServiceApplicationTests {

    /** Fails if any bean definition is broken. */
    @Test
    void contextLoads() {
    }
}
