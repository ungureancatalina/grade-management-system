package ro.tpjad.reports.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Placeholder endpoint proving the module is alive.
 *
 * <p>TODO team member 2: replace this with the real report endpoints, for
 * example {@code GET /api/reports/students/{id}/average},
 * {@code GET /api/reports/subjects/{id}/statistics} and
 * {@code GET /api/reports/ranking}. The data comes from
 * {@link ro.tpjad.reports.client.GradesClient}, which is already wired.</p>
 */
@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Averages, rankings and statistics")
public class HealthController {

    /**
     * Answers with a small status payload.
     *
     * @return the service name and a fixed status string
     */
    @GetMapping("/ping")
    @Operation(summary = "Check that the reports service is running")
    public Map<String, String> ping() {
        return Map.of(
                "service", "reports-service",
                "status", "up",
                "note", "skeleton, report endpoints are still to be implemented");
    }
}
