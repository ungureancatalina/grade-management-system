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
import ro.tpjad.grades.dto.GradeRequest;
import ro.tpjad.grades.dto.GradeResponse;
import ro.tpjad.grades.service.GradeService;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for grades, published under {@code /api/grades}.
 *
 * <p>These are the endpoints the reports service calls over HTTP, so the shape
 * of {@link GradeResponse} is effectively the contract between the two
 * backend modules.</p>
 */
@RestController
@RequestMapping("/api/grades")
@Tag(name = "Grades", description = "Award, list, update and delete grades")
public class GradeController {

    private final GradeService gradeService;

    /**
     * Constructor injection of the grade service.
     *
     * @param gradeService grade business rules
     */
    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    /**
     * Lists grades, optionally narrowed to one student or one subject.
     *
     * @param studentId optional student filter
     * @param subjectId optional subject filter
     * @return HTTP 200 with the matching grades
     */
    @GetMapping
    @Operation(summary = "List grades",
            description = "Returns every grade, or only those of one student or one subject")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "404", description = "The student or subject filter is unknown")
    })
    public List<GradeResponse> list(
            @Parameter(description = "Return only the grades of this student")
            @RequestParam(required = false) Long studentId,
            @Parameter(description = "Return only the grades of this subject")
            @RequestParam(required = false) Long subjectId) {

        if (studentId != null) {
            return gradeService.findByStudent(studentId);
        }
        if (subjectId != null) {
            return gradeService.findBySubject(subjectId);
        }
        return gradeService.findAll();
    }

    /**
     * Loads one grade by identifier.
     *
     * @param id identifier taken from the path
     * @return HTTP 200 with the grade
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get one grade")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grade found"),
            @ApiResponse(responseCode = "404", description = "No grade with that id")
    })
    public GradeResponse getOne(@PathVariable Long id) {
        return gradeService.findById(id);
    }

    /**
     * Awards a grade.
     *
     * @param request validated payload
     * @return HTTP 201 with the stored grade and a Location header
     */
    @PostMapping
    @Operation(summary = "Award a grade",
            description = "A student can hold only one grade per subject")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Grade created"),
            @ApiResponse(responseCode = "400", description = "Payload failed validation"),
            @ApiResponse(responseCode = "404", description = "Unknown student or subject"),
            @ApiResponse(responseCode = "409", description = "That student already has a grade for that subject")
    })
    public ResponseEntity<GradeResponse> create(@Valid @RequestBody GradeRequest request) {
        GradeResponse created = gradeService.create(request);
        return ResponseEntity
                .created(URI.create("/api/grades/" + created.id()))
                .body(created);
    }

    /**
     * Updates a grade.
     *
     * @param id      identifier of the grade to update
     * @param request validated payload
     * @return HTTP 200 with the updated grade
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a grade")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grade updated"),
            @ApiResponse(responseCode = "400", description = "Payload failed validation"),
            @ApiResponse(responseCode = "404", description = "Unknown grade, student or subject"),
            @ApiResponse(responseCode = "409", description = "That student already has a grade for that subject")
    })
    public GradeResponse update(@PathVariable Long id,
                                @Valid @RequestBody GradeRequest request) {
        return gradeService.update(id, request);
    }

    /**
     * Deletes a grade.
     *
     * @param id identifier of the grade to delete
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a grade")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Grade deleted"),
            @ApiResponse(responseCode = "404", description = "No grade with that id")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        gradeService.delete(id);
    }
}
