package ro.tpjad.grades.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import ro.tpjad.grades.entity.Grade;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.entity.Subject;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Repository tests running against an in-memory H2 database.
 *
 * <p>These prove that the hand written JPQL queries compile and return what
 * the service layer expects, which mocked repositories can never show.</p>
 */
@DataJpaTest
@ActiveProfiles("test")
@DisplayName("Repositories on a real database")
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private GradeRepository gradeRepository;

    /** Used to control the persistence context when testing the cascades. */
    @Autowired
    private TestEntityManager entityManager;

    private Student popescu;
    private Subject tpjad;

    @BeforeEach
    void seed() {
        popescu = studentRepository.save(new Student("Andrei", "Popescu",
                "andrei.popescu@student.ro", "SDI2026002", 1));
        studentRepository.save(new Student("Maria", "Ionescu",
                "maria.ionescu@student.ro", "SDI2026003", 2));

        tpjad = subjectRepository.save(new Subject("TPJAD",
                "Java Technologies for Distributed Applications", "Ioan Badarinza", 6, 1));

        gradeRepository.save(new Grade(popescu, tpjad, 9,
                LocalDate.of(2026, 2, 5), "First try"));
    }

    @Test
    @DisplayName("finds a student by e-mail")
    void findByEmail() {
        assertThat(studentRepository.findByEmail("andrei.popescu@student.ro"))
                .isPresent()
                .get()
                .extracting(Student::getLastName).isEqualTo("Popescu");
    }

    @Test
    @DisplayName("search by name is case insensitive and matches a fragment")
    void searchByNameIsCaseInsensitive() {
        assertThat(studentRepository.searchByName("pOp")).hasSize(1);
        // "esc" is a fragment of both Popescu and Ionescu
        assertThat(studentRepository.searchByName("ESC")).hasSize(2);
        assertThat(studentRepository.searchByName("maria")).hasSize(1);
        assertThat(studentRepository.searchByName("zzz")).isEmpty();
    }

    @Test
    @DisplayName("filters students by year of study")
    void findByStudyYear() {
        assertThat(studentRepository.findByStudyYearOrderByLastNameAsc(1)).hasSize(1);
        assertThat(studentRepository.findByStudyYearOrderByLastNameAsc(5)).isEmpty();
    }

    @Test
    @DisplayName("the detailed query loads the student and the subject in one go")
    void findAllDetailedLoadsParents() {
        List<Grade> grades = gradeRepository.findAllDetailed();

        assertThat(grades).hasSize(1);
        assertThat(grades.getFirst().getStudent().getFullName()).isEqualTo("Andrei Popescu");
        assertThat(grades.getFirst().getSubject().getCode()).isEqualTo("TPJAD");
    }

    @Test
    @DisplayName("detects an existing student and subject pair")
    void existsByStudentAndSubject() {
        assertThat(gradeRepository.existsByStudentIdAndSubjectId(
                popescu.getId(), tpjad.getId())).isTrue();
        assertThat(gradeRepository.existsByStudentIdAndSubjectId(
                popescu.getId(), 999L)).isFalse();
    }

    @Test
    @DisplayName("deleting a student cascades to their grades")
    void deletingStudentRemovesGrades() {
        Long studentId = popescu.getId();
        assertThat(gradeRepository.countByStudentId(studentId)).isEqualTo(1);

        // The seed inserted the grade directly, so the in memory student does
        // not know about it yet. Flushing and clearing forces Hibernate to
        // reload the student with its grade collection, which is what makes
        // the cascade fire.
        entityManager.flush();
        entityManager.clear();

        studentRepository.delete(studentRepository.findById(studentId).orElseThrow());
        studentRepository.flush();

        assertThat(studentRepository.findById(studentId)).isEmpty();
        assertThat(gradeRepository.countByStudentId(studentId)).isZero();
    }

    @Test
    @DisplayName("finds a subject by its code")
    void findSubjectByCode() {
        assertThat(subjectRepository.findByCode("TPJAD")).isPresent();
        assertThat(subjectRepository.findByCode("NOPE")).isEmpty();
    }
}
