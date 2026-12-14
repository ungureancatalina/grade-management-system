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
import ro.tpjad.grades.dto.StudentRequest;
import ro.tpjad.grades.dto.StudentResponse;
import ro.tpjad.grades.service.GradeService;
import ro.tpjad.grades.service.StudentService;

import java.net.URI;
import java.util.List;

/**
 * REST endpoints for students, published under {@code /api/students}.
 *
 * <p>Each method is a thin adapter: it validates the payload through
 * {@code @Valid}, calls the service and wraps the result in the right HTTP
 * status. Swagger reads the annotations below to build the documentation page
 * served at {@code /swagger-ui.html}.</p>
 */
@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Create, read, update, delete and search students")
public class StudentController {

    private final StudentService studentService;
    private final GradeService gradeService;

    /**
     * Constructor injection of the two services this controller delegates to.
     *
     * @param studentService student business rules
     * @param gradeService   used for the nested grades endpoint
     */
    public StudentController(StudentService studentService, GradeService gradeService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
    }

    /**
     * Lists students, optionally filtered by name or by year of study.
     *
     * @param name      optional fragment of the first or last name
     * @param studyYear optional year of study
     * @return HTTP 200 with the matching students
     */
    @GetMapping
    @Operation(summary = "List students",
            description = "Returns every student. Pass name to search, or studyYear to filter by year.")
    @ApiResponse(responseCode = "200", description = "List returned")
    public List<StudentResponse> list(
            @Parameter(description = "Fragment of the first or last name")
            @RequestParam(required = false) String name,
            @Parameter(description = "Year of study, 1 to 6")
            @RequestParam(required = false) Integer studyYear) {

        if (name != null && !name.isBlank()) {
            return studentService.searchByName(name);
        }
        if (studyYear != null) {
            return studentService.findByStudyYear(studyYear);
        }
        return studentService.findAll();
    }

    /**
     * Loads one student by identifier.
     *
     * @param id identifier taken from the path
     * @return HTTP 200 with the student
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get one student")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "No student with that id")
    })
    public StudentResponse getOne(@PathVariable Long id) {
        return studentService.findById(id);
    }

    /**
     * Lists the grades of one student. Kept on this controller because it reads
     * naturally as a sub resource of a student.
     *
     * @param id identifier of the student
     * @return HTTP 200 with that student's grades
     */
    @GetMapping("/{id}/grades")
    @Operation(summary = "List the grades of one student",
            description = "Used by the student detail page and by the reports service")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "404", description = "No student with that id")
    })
    public List<GradeResponse> gradesOf(@PathVariable Long id) {
        return gradeService.findByStudent(id);
    }

    /**
     * Creates a student.
     *
     * @param request validated payload
     * @return HTTP 201 with the stored student and a Location header
     */
    @PostMapping
    @Operation(summary = "Create a student")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Payload failed validation"),
            @ApiResponse(responseCode = "409", description = "E-mail or registration number already used")
    })
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentResponse created = studentService.create(request);
        return ResponseEntity
                .created(URI.create("/api/students/" + created.id()))
                .body(created);
    }

    /**
     * Updates a student.
     *
     * @param id      identifier of the student to update
     * @param request validated payload
     * @return HTTP 200 with the updated student
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update a student")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "400", description = "Payload failed validation"),
            @ApiResponse(responseCode = "404", description = "No student with that id"),
            @ApiResponse(responseCode = "409", description = "E-mail or registration number already used")
    })
    public StudentResponse update(@PathVariable Long id,
                                  @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    /**
     * Deletes a student and their grades.
     *
     * @param id identifier of the student to delete
     * @return HTTP 204 with no body
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student", description = "Also deletes every grade of that student")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "No student with that id")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        studentService.delete(id);
    }
}
