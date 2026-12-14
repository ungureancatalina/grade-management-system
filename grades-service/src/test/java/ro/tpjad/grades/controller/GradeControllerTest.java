package ro.tpjad.grades.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ro.tpjad.grades.dto.GradeRequest;
import ro.tpjad.grades.dto.GradeResponse;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.service.GradeService;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web layer tests for {@link GradeController}.
 */
@WebMvcTest(GradeController.class)
@DisplayName("GradeController")
class GradeControllerTest {

    private static final LocalDate EXAM_DATE = LocalDate.of(2026, 2, 5);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GradeService gradeService;

    private static GradeResponse sample() {
        return new GradeResponse(1L, 1L, "Andrei Popescu", 1L,
                "Java Technologies for Distributed Applications", "TPJAD", 6,
                9, EXAM_DATE, null, true);
    }

    @Test
    @DisplayName("GET /api/grades returns the flattened payload")
    void listReturnsGrades() throws Exception {
        when(gradeService.findAll()).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/grades"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Andrei Popescu"))
                .andExpect(jsonPath("$[0].subjectCode").value("TPJAD"))
                .andExpect(jsonPath("$[0].examDate").value("2026-02-05"))
                .andExpect(jsonPath("$[0].passing").value(true));
    }

    @Test
    @DisplayName("GET /api/grades?studentId=1 filters by student")
    void listFiltersByStudent() throws Exception {
        when(gradeService.findByStudent(1L)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/grades").param("studentId", "1"))
                .andExpect(status().isOk());

        verify(gradeService).findByStudent(1L);
    }

    @Test
    @DisplayName("GET /api/grades?subjectId=1 filters by subject")
    void listFiltersBySubject() throws Exception {
        when(gradeService.findBySubject(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/grades").param("subjectId", "1"))
                .andExpect(status().isOk());

        verify(gradeService).findBySubject(1L);
    }

    @Test
    @DisplayName("POST /api/grades returns 201")
    void createReturns201() throws Exception {
        when(gradeService.create(any(GradeRequest.class))).thenReturn(sample());

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(1L, 1L, 9, EXAM_DATE)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.value").value(9));
    }

    @Test
    @DisplayName("POST /api/grades rejects a mark outside 1 to 10")
    void createRejectsOutOfRangeValue() throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(1L, 1L, 12, EXAM_DATE)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.value").exists());
    }

    @Test
    @DisplayName("POST /api/grades rejects an exam date in the future")
    void createRejectsFutureExamDate() throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(1L, 1L, 9, LocalDate.now().plusDays(1))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.examDate").exists());
    }

    @Test
    @DisplayName("POST /api/grades rejects a payload with no student")
    void createRejectsMissingStudent() throws Exception {
        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(null, 1L, 9, EXAM_DATE)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.studentId").exists());
    }

    @Test
    @DisplayName("POST /api/grades returns 409 when the pair already has a grade")
    void createReturns409OnDuplicatePair() throws Exception {
        when(gradeService.create(any(GradeRequest.class)))
                .thenThrow(new DuplicateResourceException("already has a grade"));

        mockMvc.perform(post("/api/grades")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(1L, 1L, 9, EXAM_DATE)))
                .andExpect(status().isConflict());
    }

    /**
     * Builds a grade payload by hand so that null fields can be sent too.
     *
     * @param studentId student identifier, may be {@code null}
     * @param subjectId subject identifier
     * @param value     the mark
     * @param examDate  day of the exam
     * @return the JSON body to post
     */
    private String payload(Long studentId, Long subjectId, Integer value, LocalDate examDate)
            throws Exception {
        ObjectMapper writer = new ObjectMapper().registerModule(new JavaTimeModule());
        return writer.writeValueAsString(new GradeRequest(studentId, subjectId, value, examDate, null));
    }
}
