package ro.tpjad.grades.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.tpjad.grades.dto.StudentRequest;
import ro.tpjad.grades.dto.StudentResponse;
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.exception.ResourceNotFoundException;
import ro.tpjad.grades.service.GradeService;
import ro.tpjad.grades.service.StudentService;
import ro.tpjad.grades.service.SubjectService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Web layer tests for StudentController
@WebMvcTest(StudentController.class)
@DisplayName("StudentController")
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private GradeService gradeService;

    @MockitoBean
    private SubjectService subjectService;

    private static StudentResponse sample() {
        return new StudentResponse(1L, "Andrei", "Popescu", "Andrei Popescu",
                "andrei.popescu@student.ro", "SDI2026002", 1, 3L);
    }

    @Test
    @DisplayName("GET /api/students returns the list as JSON")
    void listReturnsStudents() throws Exception {
        when(studentService.findAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].fullName").value("Andrei Popescu"))
                .andExpect(jsonPath("$[0].gradeCount").value(3));
    }

    @Test
    @DisplayName("GET /api/students?name=pop delegates to the search")
    void listWithNameDelegatesToSearch() throws Exception {
        when(studentService.searchByName("pop")).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/students").param("name", "pop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", org.hamcrest.Matchers.hasSize(1)));

        verify(studentService).searchByName("pop");
    }

    @Test
    @DisplayName("GET /api/students?studyYear=2 filters by year")
    void listWithStudyYearFilters() throws Exception {
        when(studentService.findByStudyYear(2)).thenReturn(List.of());

        mockMvc.perform(get("/api/students").param("studyYear", "2"))
                .andExpect(status().isOk());

        verify(studentService).findByStudyYear(2);
    }

    @Test
    @DisplayName("GET /api/students/{id} returns 404 for an unknown id")
    void getOneReturns404() throws Exception {
        when(studentService.findById(99L))
                .thenThrow(new ResourceNotFoundException("Student", 99L));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Student with id 99 was not found"));
    }

    @Test
    @DisplayName("POST /api/students returns 201 and a Location header")
    void createReturns201() throws Exception {
        when(studentService.create(any(StudentRequest.class))).thenReturn(sample());

        StudentRequest request = new StudentRequest("Andrei", "Popescu",
                "andrei.popescu@student.ro", "SDI2026002", 1);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/students/1"))
                .andExpect(jsonPath("$.email").value("andrei.popescu@student.ro"));
    }

    @Test
    @DisplayName("POST /api/students rejects an invalid payload with field errors")
    void createRejectsInvalidPayload() throws Exception {
        StudentRequest invalid = new StudentRequest("", "Popescu",
                "not-an-email", "SDI2026002", 9);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.firstName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.studyYear").exists());
    }

    @Test
    @DisplayName("POST /api/students returns 409 on a duplicate e-mail")
    void createReturns409OnDuplicate() throws Exception {
        when(studentService.create(any(StudentRequest.class)))
                .thenThrow(new DuplicateResourceException("A student with e-mail x already exists"));

        StudentRequest request = new StudentRequest("Andrei", "Popescu",
                "andrei.popescu@student.ro", "SDI2026002", 1);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("DELETE /api/students/{id} returns 204")
    void deleteReturns204() throws Exception {
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());

        verify(studentService).delete(1L);
    }

    @Test
    @DisplayName("DELETE /api/students/{id} returns 404 for an unknown id")
    void deleteReturns404() throws Exception {
        doThrow(new ResourceNotFoundException("Student", 99L))
                .when(studentService).delete(eq(99L));

        mockMvc.perform(delete("/api/students/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/students/{id}/grades delegates to the grade service")
    void gradesOfDelegates() throws Exception {
        when(gradeService.findByStudent(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/students/1/grades"))
                .andExpect(status().isOk());

        verify(gradeService).findByStudent(1L);
    }

    @Test
    @DisplayName("GET /api/students/{id}/subjects returns only that student's subjects")
    void subjectsOfReturnsTheSubjectsOfOneStudent() throws Exception {
        when(studentService.findById(1L)).thenReturn(sample());
        when(subjectService.findByStudent(1L)).thenReturn(List.of(
                new SubjectResponse(4L, "TPJAD", "Java Technologies", "Ioan Badarinza", 6, 1, 1L)));

        mockMvc.perform(get("/api/students/1/subjects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].code").value("TPJAD"));
    }

    @Test
    @DisplayName("GET /api/students/{id}/subjects answers 404 for an unknown student")
    void subjectsOfUnknownStudentIsNotFound() throws Exception {
        when(studentService.findById(99L)).thenThrow(new ResourceNotFoundException("Student", 99L));

        mockMvc.perform(get("/api/students/99/subjects"))
                .andExpect(status().isNotFound());
    }
}
