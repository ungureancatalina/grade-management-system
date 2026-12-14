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
import ro.tpjad.grades.dto.StudentRequest;
import ro.tpjad.grades.dto.StudentResponse;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.exception.ResourceNotFoundException;
import ro.tpjad.grades.mapper.EntityMapper;
import ro.tpjad.grades.repository.GradeRepository;
import ro.tpjad.grades.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link StudentService}, with both repositories mocked so no
 * database is involved and only the business rules are exercised.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("StudentService")
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private GradeRepository gradeRepository;

    /** The real mapper is used, it has no dependencies of its own. */
    @Spy
    private EntityMapper mapper = new EntityMapper();

    @InjectMocks
    private StudentService studentService;

    private Student popescu;
    private Student ionescu;

    @BeforeEach
    void setUp() {
        popescu = TestData.student(1L, "Andrei", "Popescu",
                "andrei.popescu@student.ro", "SDI2026002", 1);
        ionescu = TestData.student(2L, "Maria", "Ionescu",
                "maria.ionescu@student.ro", "SDI2026003", 2);
    }

    @Test
    @DisplayName("lists students sorted by last name then first name")
    void findAllSortsByName() {
        when(studentRepository.findAll()).thenReturn(List.of(popescu, ionescu));
        when(gradeRepository.countByStudentId(anyLong())).thenReturn(0L);

        List<StudentResponse> result = studentService.findAll();

        assertThat(result).extracting(StudentResponse::lastName)
                .containsExactly("Ionescu", "Popescu");
    }

    @Test
    @DisplayName("returns the grade count together with each student")
    void findAllIncludesGradeCount() {
        when(studentRepository.findAll()).thenReturn(List.of(popescu));
        when(gradeRepository.countByStudentId(1L)).thenReturn(3L);

        List<StudentResponse> result = studentService.findAll();

        assertThat(result).singleElement()
                .extracting(StudentResponse::gradeCount).isEqualTo(3L);
    }

    @Test
    @DisplayName("loads one student by id")
    void findByIdReturnsStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(popescu));
        when(gradeRepository.countByStudentId(1L)).thenReturn(2L);

        StudentResponse result = studentService.findById(1L);

        assertThat(result.fullName()).isEqualTo("Andrei Popescu");
        assertThat(result.gradeCount()).isEqualTo(2L);
    }

    @Test
    @DisplayName("fails with 404 semantics when the id is unknown")
    void findByIdThrowsWhenMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Student with id 99");
    }

    @Test
    @DisplayName("treats a blank search term as no filter")
    void searchWithBlankTermReturnsEverything() {
        when(studentRepository.findAll()).thenReturn(List.of(popescu));
        when(gradeRepository.countByStudentId(anyLong())).thenReturn(0L);

        assertThat(studentService.searchByName("   ")).hasSize(1);
        verify(studentRepository, never()).searchByName(anyString());
    }

    @Test
    @DisplayName("trims the search term before querying")
    void searchTrimsTerm() {
        when(studentRepository.searchByName("pop")).thenReturn(List.of(popescu));
        when(gradeRepository.countByStudentId(anyLong())).thenReturn(0L);

        assertThat(studentService.searchByName("  pop  ")).hasSize(1);
        verify(studentRepository).searchByName("pop");
    }

    @Test
    @DisplayName("normalises e-mail and registration number when creating")
    void createNormalisesFields() {
        when(studentRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(studentRepository.findByRegistrationNumber(anyString())).thenReturn(Optional.empty());
        when(studentRepository.save(any(Student.class))).thenAnswer(call -> call.getArgument(0));

        studentService.create(new StudentRequest("  Ana ", " Pop ",
                "  ANA.POP@Student.RO ", " sdi2026099 ", 1));

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(captor.capture());
        Student saved = captor.getValue();

        assertThat(saved.getFirstName()).isEqualTo("Ana");
        assertThat(saved.getLastName()).isEqualTo("Pop");
        assertThat(saved.getEmail()).isEqualTo("ana.pop@student.ro");
        assertThat(saved.getRegistrationNumber()).isEqualTo("SDI2026099");
    }

    @Test
    @DisplayName("refuses a second student with the same e-mail")
    void createRejectsDuplicateEmail() {
        when(studentRepository.findByEmail("andrei.popescu@student.ro"))
                .thenReturn(Optional.of(popescu));

        StudentRequest request = new StudentRequest("Andrei", "Popescu",
                "andrei.popescu@student.ro", "SDI2026777", 1);

        assertThatThrownBy(() -> studentService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("refuses a second student with the same registration number")
    void createRejectsDuplicateRegistrationNumber() {
        when(studentRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(studentRepository.findByRegistrationNumber("SDI2026002"))
                .thenReturn(Optional.of(popescu));

        StudentRequest request = new StudentRequest("Alt", "Student",
                "alt.student@student.ro", "SDI2026002", 1);

        assertThatThrownBy(() -> studentService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("registration number");
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("lets a student keep their own e-mail when updating")
    void updateAllowsKeepingOwnEmail() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(popescu));
        when(studentRepository.findByEmail("andrei.popescu@student.ro"))
                .thenReturn(Optional.of(popescu));
        when(studentRepository.findByRegistrationNumber("SDI2026002"))
                .thenReturn(Optional.of(popescu));
        when(studentRepository.save(any(Student.class))).thenAnswer(call -> call.getArgument(0));
        when(gradeRepository.countByStudentId(1L)).thenReturn(1L);

        StudentResponse result = studentService.update(1L, new StudentRequest(
                "Andrei", "Popescu-Ionescu", "andrei.popescu@student.ro", "SDI2026002", 2));

        assertThat(result.lastName()).isEqualTo("Popescu-Ionescu");
        assertThat(result.studyYear()).isEqualTo(2);
    }

    @Test
    @DisplayName("refuses to move an e-mail that belongs to somebody else")
    void updateRejectsEmailOfAnotherStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(popescu));
        when(studentRepository.findByEmail("maria.ionescu@student.ro"))
                .thenReturn(Optional.of(ionescu));

        StudentRequest request = new StudentRequest("Andrei", "Popescu",
                "maria.ionescu@student.ro", "SDI2026002", 1);

        assertThatThrownBy(() -> studentService.update(1L, request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(studentRepository, never()).save(any());
    }

    @Test
    @DisplayName("deletes an existing student")
    void deleteRemovesStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(popescu));

        studentService.delete(1L);

        verify(studentRepository).delete(popescu);
    }

    @Test
    @DisplayName("fails when deleting an unknown student")
    void deleteThrowsWhenMissing() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(studentRepository, never()).delete(any());
    }
}
