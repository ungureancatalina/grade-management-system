package ro.tpjad.reports.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ro.tpjad.reports.client.AuthClient;
import ro.tpjad.reports.dto.ApiError;
import ro.tpjad.reports.dto.GradeDistribution;
import ro.tpjad.reports.dto.OverallReport;
import ro.tpjad.reports.dto.RankingEntry;
import ro.tpjad.reports.dto.StudentAverage;
import ro.tpjad.reports.dto.SubjectStatistics;
import ro.tpjad.reports.service.ReportService;

import java.util.List;

// Only the personal report is also available to students
@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Averages, rankings and statistics")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Missing, invalid, expired or revoked login token",
                content = @Content(schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "403", description = "The account cannot read this report",
                content = @Content(schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "503", description = "The grades or authentication service is unavailable",
                content = @Content(schema = @Schema(implementation = ApiError.class)))
})
public class ReportController {

    private final ReportService reportService;
    private final AuthClient authClient;

    public ReportController(ReportService reportService, AuthClient authClient) {
        this.reportService = reportService;
        this.authClient = authClient;
    }

    @GetMapping("/students/{id}/average")
    @Operation(summary = "Get a student's averages",
            description = "Returns simple and credit-weighted averages, credits, pass rate and position. "
                    + "A student can only request their own report.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student report returned"),
            @ApiResponse(responseCode = "400", description = "Invalid student id",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Unknown student",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public StudentAverage studentAverage(
            @Parameter(description = "Student id") @PathVariable @Positive Long id,
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {
        authClient.requireTeacherOrOwner(authorization, id);
        return reportService.studentAverage(id);
    }

    @GetMapping("/subjects/{id}/statistics")
    @Operation(summary = "Get subject statistics",
            description = "Returns the average, highest and lowest marks and pass rate for teachers.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subject statistics returned"),
            @ApiResponse(responseCode = "400", description = "Invalid subject id",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Unknown subject",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SubjectStatistics subjectStatistics(
            @Parameter(description = "Subject id") @PathVariable @Positive Long id,
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {
        authClient.requireTeacher(authorization);
        return reportService.subjectStatistics(id);
    }

    @GetMapping("/subjects/{id}/distribution")
    @Operation(summary = "Get a subject's grade distribution",
            description = "Returns ten counts in order from 1 to 10, including zeros. Teachers only.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grade distribution returned"),
            @ApiResponse(responseCode = "400", description = "Invalid subject id",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Unknown subject",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<GradeDistribution> distribution(
            @Parameter(description = "Subject id") @PathVariable @Positive Long id,
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {
        authClient.requireTeacher(authorization);
        return reportService.distribution(id);
    }

    @GetMapping("/ranking")
    @Operation(summary = "Rank students",
            description = "Highest weighted average first. Tied students share a position. Teachers only.")
    @ApiResponse(responseCode = "200", description = "Ranking returned")
    public List<RankingEntry> ranking(
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {
        authClient.requireTeacher(authorization);
        return reportService.ranking();
    }

    @GetMapping("/overview")
    @Operation(summary = "Get overall statistics",
            description = "Returns totals, averages, pass rate and the first student in the ranking. Teachers only.")
    @ApiResponse(responseCode = "200", description = "Overview returned")
    public OverallReport overview(
            @Parameter(hidden = true) @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false)
            String authorization) {
        authClient.requireTeacher(authorization);
        return reportService.overview();
    }
}
