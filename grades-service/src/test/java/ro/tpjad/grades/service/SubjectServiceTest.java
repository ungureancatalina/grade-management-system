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
import ro.tpjad.grades.dto.SubjectRequest;
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.entity.Subject;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.exception.ResourceNotFoundException;
import ro.tpjad.grades.mapper.EntityMapper;
import ro.tpjad.grades.repository.GradeRepository;
import ro.tpjad.grades.repository.SubjectRepository;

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

// Unit tests for SubjectService with mocked repositories
@ExtendWith(MockitoExtension.class)
@DisplayName("SubjectService")
class SubjectServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private GradeRepository gradeRepository;

    @Spy
    private EntityMapper mapper = new EntityMapper();

    @InjectMocks
    private SubjectService subjectService;

    private Subject tpjad;
    private Subject dataMining;

    @BeforeEach
    void setUp() {
        tpjad = TestData.subject(1L, "TPJAD",
                "Java Technologies for Distributed Applications", "Ioan Badarinza", 6, 1);
        dataMining = TestData.subject(2L, "DM", "Data Mining", "Paul Georgescu", 6, 2);
    }

    @Test
    @DisplayName("lists subjects sorted by name")
    void findAllSortsByName() {
        when(subjectRepository.findAll()).thenReturn(List.of(tpjad, dataMining));
        when(gradeRepository.countBySubjectId(anyLong())).thenReturn(0L);

        List<SubjectResponse> result = subjectService.findAll();

        assertThat(result).extracting(SubjectResponse::name)
                .containsExactly("Data Mining",
                        "Java Technologies for Distributed Applications");
    }

    @Test
    @DisplayName("loads one subject by id")
    void findByIdReturnsSubject() {
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(tpjad));
        when(gradeRepository.countBySubjectId(1L)).thenReturn(5L);

        SubjectResponse result = subjectService.findById(1L);

        assertThat(result.code()).isEqualTo("TPJAD");
        assertThat(result.gradeCount()).isEqualTo(5L);
    }

    @Test
    @DisplayName("fails when the subject id is unknown")
    void findByIdThrowsWhenMissing() {
        when(subjectRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subjectService.findById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Subject with id 42");
    }

    @Test
    @DisplayName("upper cases the code when creating")
    void createUpperCasesCode() {
        when(subjectRepository.findByCode("MAC")).thenReturn(Optional.empty());
        when(subjectRepository.save(any(Subject.class))).thenAnswer(call -> call.getArgument(0));

        subjectService.create(new SubjectRequest(" mac ",
                " Mobile and Cloud Applications ", " Irina Toma ", 5, 2));

        ArgumentCaptor<Subject> captor = ArgumentCaptor.forClass(Subject.class);
        verify(subjectRepository).save(captor.capture());

        assertThat(captor.getValue().getCode()).isEqualTo("MAC");
        assertThat(captor.getValue().getName()).isEqualTo("Mobile and Cloud Applications");
        assertThat(captor.getValue().getTeacher()).isEqualTo("Irina Toma");
    }

    @Test
    @DisplayName("refuses a duplicate subject code")
    void createRejectsDuplicateCode() {
        when(subjectRepository.findByCode("TPJAD")).thenReturn(Optional.of(tpjad));

        SubjectRequest request = new SubjectRequest("TPJAD", "Another course",
                "Someone Else", 4, 1);

        assertThatThrownBy(() -> subjectService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("TPJAD");
        verify(subjectRepository, never()).save(any());
    }

    @Test
    @DisplayName("updates every field of a subject")
    void updateChangesFields() {
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(tpjad));
        when(subjectRepository.findByCode("TPJAD")).thenReturn(Optional.of(tpjad));
        when(subjectRepository.save(any(Subject.class))).thenAnswer(call -> call.getArgument(0));
        when(gradeRepository.countBySubjectId(1L)).thenReturn(2L);

        SubjectResponse result = subjectService.update(1L, new SubjectRequest(
                "TPJAD", "Distributed Java", "Ioan Badarinza", 7, 1));

        assertThat(result.name()).isEqualTo("Distributed Java");
        assertThat(result.credits()).isEqualTo(7);
    }

    @Test
    @DisplayName("refuses to take a code used by another subject")
    void updateRejectsCodeOfAnotherSubject() {
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(tpjad));
        when(subjectRepository.findByCode("DM")).thenReturn(Optional.of(dataMining));

        SubjectRequest request = new SubjectRequest("DM", "Something", "Teacher", 5, 1);

        assertThatThrownBy(() -> subjectService.update(1L, request))
                .isInstanceOf(DuplicateResourceException.class);
        verify(subjectRepository, never()).save(any());
    }

    @Test
    @DisplayName("searches subjects by a fragment of the name")
    void searchDelegatesToRepository() {
        when(subjectRepository.findByNameContainingIgnoreCaseOrderByNameAsc("data"))
                .thenReturn(List.of(dataMining));
        when(gradeRepository.countBySubjectId(anyLong())).thenReturn(0L);

        assertThat(subjectService.searchByName(" data ")).hasSize(1);
        verify(subjectRepository).findByNameContainingIgnoreCaseOrderByNameAsc("data");
    }

    @Test
    @DisplayName("a blank search term returns the whole list")
    void searchWithBlankTermReturnsEverything() {
        when(subjectRepository.findAll()).thenReturn(List.of(tpjad, dataMining));
        when(gradeRepository.countBySubjectId(anyLong())).thenReturn(0L);

        assertThat(subjectService.searchByName("")).hasSize(2);
        verify(subjectRepository, never())
                .findByNameContainingIgnoreCaseOrderByNameAsc(anyString());
    }

    @Test
    @DisplayName("deletes an existing subject")
    void deleteRemovesSubject() {
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(tpjad));

        subjectService.delete(1L);

        verify(subjectRepository).delete(tpjad);
    }

    @Test
    @DisplayName("findByStudent returns only the subjects that student has a grade in")
    void findByStudentReturnsOnlyTheirSubjects() {
        Subject tpjad = TestData.subject(4L, "TPJAD", "Java Technologies", "Ioan Badarinza", 6, 1);
        when(subjectRepository.findByStudentId(1L)).thenReturn(List.of(tpjad));
        when(gradeRepository.countBySubjectId(4L)).thenReturn(1L);

        List<SubjectResponse> found = subjectService.findByStudent(1L);

        assertThat(found).hasSize(1);
        assertThat(found.get(0).code()).isEqualTo("TPJAD");
        verify(subjectRepository, never()).findAll();
    }

    @Test
    @DisplayName("findByStudent returns nothing for a student with no grades")
    void findByStudentWithNoGradesReturnsEmpty() {
        when(subjectRepository.findByStudentId(7L)).thenReturn(List.of());

        assertThat(subjectService.findByStudent(7L)).isEmpty();
    }
}
