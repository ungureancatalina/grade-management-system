package ro.tpjad.grades.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ro.tpjad.grades.dto.GradeResponse;
import ro.tpjad.grades.dto.SubjectRequest;
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.service.GradeService;
import ro.tpjad.grades.service.SubjectService;

import java.net.URI;
import java.util.List;

// REST endpoints for subjects, published under /api/subjects
@RestController
@RequestMapping("/api/subjects")
@Tag(name = "Subjects", description = "Create, read, update and delete subjects")
public class SubjectController {

    private final SubjectService subjectService;
    private final GradeService gradeService;

    // Constructor injection of the two services this controller delegates to
    public SubjectController(SubjectService subjectService, GradeService gradeService) {
        this.subjectService = subjectService;
        this.gradeService = gradeService;
    }

    // Lists subjects, optionally filtered by name or by semester
    @GetMapping
    @Operation(summary = "List subjects",
            description = "Returns every subject. Pass name to search, or semester to filter.")
    @ApiResponse(responseCode = "200", description = "List returned")
    public List<SubjectResponse> list(
            @Parameter(description = "Fragment of the subject name")
            @RequestParam(required = false) String name,
            @Parameter(description = "Semester, 1 or 2")
            @RequestParam(required = false) Integer semester) {

        if (name != null && !name.isBlank()) {
            return subjectService.searchByName(name);
        }
        if (semester != null) {
            return subjectService.findBySemester(semester);
        }
        return subjectService.findAll();
    }

    // Loads one subject by identifier
    @GetMapping("/{id}")
    @Operation(summary = "Get one subject")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subject found"),
            @ApiResponse(responseCode = "404", description = "No subject with that id")
    })
    public SubjectResponse getOne(@PathVariable Long id) {
        return subjectService.findById(id);
    }

    // Lists the grades recorded for one subject
    @GetMapping("/{id}/grades")
    @Operation(summary = "List the grades of one subject",
            description = "Used by the subject detail page and by the reports service")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "404", description = "No subject with that id")
    })
    public List<GradeResponse> gradesOf(@PathVariable Long id) {
        return gradeService.findBySubject(id);
    }

    // Creates a subject
    @PostMapping
    @Operation(summary = "Create a subject")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Subject created"),
            @ApiResponse(responseCode = "400", description = "Payload failed validation"),
            @ApiResponse(responseCode = "409", description = "Code already used")
    })
    public ResponseEntity<SubjectResponse> create(@Valid @RequestBody SubjectRequest request) {
        SubjectResponse created = subjectService.create(request);
        return ResponseEntity
                .created(URI.create("/api/subjects/" + created.id()))
                .body(created);
    }

    // Updates a subject
    @PutMapping("/{id}")
    @Operation(summary = "Update a subject")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subject updated"),
            @ApiResponse(responseCode = "400", description = "Payload failed validation"),
            @ApiResponse(responseCode = "404", description = "No subject with that id"),
            @ApiResponse(responseCode = "409", description = "Code already used")
    })
    public SubjectResponse update(@PathVariable Long id,
                                  @Valid @RequestBody SubjectRequest request) {
        return subjectService.update(id, request);
    }

    // Deletes a subject and the grades recorded for it
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a subject", description = "Also deletes every grade for that subject")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Subject deleted"),
            @ApiResponse(responseCode = "404", description = "No subject with that id")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        subjectService.delete(id);
    }
}
