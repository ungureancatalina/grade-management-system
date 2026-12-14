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
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.service.GradeService;
import ro.tpjad.grades.service.StudentService;
import ro.tpjad.grades.service.SubjectService;

import java.net.URI;
import java.util.List;

// REST endpoints for students, published under /api/students
@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "Create, read, update, delete and search students")
public class StudentController {

    private final StudentService studentService;
    private final GradeService gradeService;
    private final SubjectService subjectService;

    // Constructor injection of the services this controller delegates to
    public StudentController(StudentService studentService,
                             GradeService gradeService,
                             SubjectService subjectService) {
        this.studentService = studentService;
        this.gradeService = gradeService;
        this.subjectService = subjectService;
    }

    // Lists students, optionally filtered by name or by year of study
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

    // Loads one student by identifier
    @GetMapping("/{id}")
    @Operation(summary = "Get one student")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "No student with that id")
    })
    public StudentResponse getOne(@PathVariable Long id) {
        return studentService.findById(id);
    }

    // Lists the grades of one student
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

    // Lists the subjects one student has a grade in
    @GetMapping("/{id}/subjects")
    @Operation(summary = "List the subjects of one student",
            description = "Only the subjects this student has a grade in. "
                    + "This is what a signed in student sees in place of the whole catalogue.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List returned"),
            @ApiResponse(responseCode = "404", description = "No student with that id")
    })
    public List<SubjectResponse> subjectsOf(@PathVariable Long id) {
        studentService.findById(id);          // 404 instead of an empty list for an unknown student
        return subjectService.findByStudent(id);
    }

    // Creates a student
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

    // Updates a student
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

    // Deletes a student and their grades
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
