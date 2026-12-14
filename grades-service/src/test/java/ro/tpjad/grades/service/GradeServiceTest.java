package ro.tpjad.grades.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.tpjad.grades.TestData;
import ro.tpjad.grades.dto.GradeRequest;
import ro.tpjad.grades.dto.GradeResponse;
import ro.tpjad.grades.entity.Grade;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.entity.Subject;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.exception.ResourceNotFoundException;
import ro.tpjad.grades.mapper.EntityMapper;
import ro.tpjad.grades.repository.GradeRepository;
import ro.tpjad.grades.repository.StudentRepository;
import ro.tpjad.grades.repository.SubjectRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link GradeService}, the module the reports service depends
 * on. The rule under the most scrutiny is the one grade per student and
 * subject constraint.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("GradeService")
class GradeServiceTest {

    private static final LocalDate EXAM_DATE = LocalDate.of(2026, 2, 5);

    @Mock
    private GradeRepository gradeRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Spy
    private EntityMapper mapper = new EntityMapper();

    @InjectMocks
    private GradeService gradeService;

    private Student student;
    private Subject subject;
    private Grade grade;

    @BeforeEach
    void setUp() {
        student = TestData.student(1L, "Andrei", "Popescu",
                "andrei.popescu@student.ro", "SDI2026002", 1);
        subject = TestData.subject(1L, "TPJAD",
                "Java Technologies for Distributed Applications", "Ioan Badarinza", 6, 1);
        grade = TestData.grade(1L, student, subject, 9, EXAM_DATE);
    }

    @Test
    @DisplayName("flattens the student and subject into the response")
    void findAllFlattensParents() {
        when(gradeRepository.findAllDetailed()).thenReturn(List.of(grade));

        List<GradeResponse> result = gradeService.findAll();

        assertThat(result).singleElement().satisfies(response -> {
            assertThat(response.studentName()).isEqualTo("Andrei Popescu");
            assertThat(response.subjectCode()).isEqualTo("TPJAD");
            assertThat(response.credits()).isEqualTo(6);
            assertThat(response.value()).isEqualTo(9);
            assertThat(response.passing()).isTrue();
        });
    }

    @Test
    @DisplayName("marks a grade below 5 as not passing")
    void failingGradeIsNotPassing() {
        when(gradeRepository.findAllDetailed())
                .thenReturn(List.of(TestData.grade(2L, student, subject, 4, EXAM_DATE)));

        assertThat(gradeService.findAll()).singleElement()
                .extracting(GradeResponse::passing).isEqualTo(false);
    }

    @Test
    @DisplayName("loads one grade by id")
    void findByIdReturnsGrade() {
        when(gradeRepository.findDetailedById(1L)).thenReturn(List.of(grade));

        assertThat(gradeService.findById(1L).id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("fails when the grade id is unknown")
    void findByIdThrowsWhenMissing() {
        when(gradeRepository.findDetailedById(7L)).thenReturn(List.of());

        assertThatThrownBy(() -> gradeService.findById(7L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Grade with id 7");
    }

    @Test
    @DisplayName("lists the grades of a student")
    void findByStudentReturnsGrades() {
        when(studentRepository.existsById(1L)).thenReturn(true);
        when(gradeRepository.findByStudentIdDetailed(1L)).thenReturn(List.of(grade));

        assertThat(gradeService.findByStudent(1L)).hasSize(1);
    }

    @Test
    @DisplayName("fails instead of returning an empty list for an unknown student")
    void findByStudentThrowsWhenStudentMissing() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> gradeService.findByStudent(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student with id 99");
        verify(gradeRepository, never()).findByStudentIdDetailed(anyLong());
    }

    @Test
    @DisplayName("fails instead of returning an empty list for an unknown subject")
    void findBySubjectThrowsWhenSubjectMissing() {
        when(subjectRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> gradeService.findBySubject(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subject with id 99");
    }

    @Test
    @DisplayName("stores a grade linked to the resolved student and subject")
    void createLinksParents() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(gradeRepository.existsByStudentIdAndSubjectId(1L, 1L)).thenReturn(false);
        when(gradeRepository.save(any(Grade.class))).thenAnswer(call -> call.getArgument(0));

        gradeService.create(new GradeRequest(1L, 1L, 10, EXAM_DATE, "Well done"));

        ArgumentCaptor<Grade> captor = ArgumentCaptor.forClass(Grade.class);
        verify(gradeRepository).save(captor.capture());
        Grade saved = captor.getValue();

        assertThat(saved.getStudent()).isSameAs(student);
        assertThat(saved.getSubject()).isSameAs(subject);
        assertThat(saved.getValue()).isEqualTo(10);
        assertThat(saved.getObservations()).isEqualTo("Well done");
    }

    @Test
    @DisplayName("refuses a second grade for the same student and subject")
    void createRejectsDuplicatePair() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(gradeRepository.existsByStudentIdAndSubjectId(1L, 1L)).thenReturn(true);

        GradeRequest request = new GradeRequest(1L, 1L, 8, EXAM_DATE, null);

        assertThatThrownBy(() -> gradeService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already has a grade");
        verify(gradeRepository, never()).save(any());
    }

    @Test
    @DisplayName("refuses a grade for an unknown student")
    void createRejectsUnknownStudent() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        GradeRequest request = new GradeRequest(99L, 1L, 8, EXAM_DATE, null);

        assertThatThrownBy(() -> gradeService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student with id 99");
        verify(gradeRepository, never()).save(any());
    }

    @Test
    @DisplayName("refuses a grade for an unknown subject")
    void createRejectsUnknownSubject() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(99L)).thenReturn(Optional.empty());

        GradeRequest request = new GradeRequest(1L, 99L, 8, EXAM_DATE, null);

        assertThatThrownBy(() -> gradeService.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subject with id 99");
    }

    @Test
    @DisplayName("lets a grade keep its own student and subject when updated")
    void updateIgnoresTheRowBeingEdited() {
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(gradeRepository.existsByStudentIdAndSubjectIdAndIdNot(1L, 1L, 1L)).thenReturn(false);
        when(gradeRepository.save(any(Grade.class))).thenAnswer(call -> call.getArgument(0));

        GradeResponse result = gradeService.update(1L,
                new GradeRequest(1L, 1L, 7, EXAM_DATE, "Corrected"));

        assertThat(result.value()).isEqualTo(7);
        assertThat(result.observations()).isEqualTo("Corrected");
    }

    @Test
    @DisplayName("refuses an update that would clash with another grade")
    void updateRejectsClashWithAnotherGrade() {
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(gradeRepository.existsByStudentIdAndSubjectIdAndIdNot(1L, 1L, 1L)).thenReturn(true);

        GradeRequest request = new GradeRequest(1L, 1L, 7, EXAM_DATE, null);

        assertThatThrownBy(() -> gradeService.update(1L, request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(gradeRepository, never()).save(any());
    }

    @Test
    @DisplayName("deletes an existing grade")
    void deleteRemovesGrade() {
        when(gradeRepository.findById(1L)).thenReturn(Optional.of(grade));

        gradeService.delete(1L);

        verify(gradeRepository).delete(grade);
    }

    @Test
    @DisplayName("fails when deleting an unknown grade")
    void deleteThrowsWhenMissing() {
        when(gradeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> gradeService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(gradeRepository, never()).delete(any());
    }
}
