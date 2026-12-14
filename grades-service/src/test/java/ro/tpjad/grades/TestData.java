package ro.tpjad.grades;

import org.springframework.test.util.ReflectionTestUtils;
import ro.tpjad.grades.entity.Grade;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.entity.Subject;

import java.time.LocalDate;

// Builders for the entities used across the unit tests.
// Ids normally come from PostgreSQL, so with mocked repositories they have to be
// injected by reflection; keeping that here stops it polluting every test.
public final class TestData {

    private TestData() {
    }

    // Builds a student that already looks persisted
    public static Student student(Long id, String firstName, String lastName,
                                  String email, String registrationNumber, Integer studyYear) {
        Student student = new Student(firstName, lastName, email, registrationNumber, studyYear);
        ReflectionTestUtils.setField(student, "id", id);
        return student;
    }

    // Builds a subject that already looks persisted
    public static Subject subject(Long id, String code, String name,
                                 String teacher, Integer credits, Integer semester) {
        Subject subject = new Subject(code, name, teacher, credits, semester);
        ReflectionTestUtils.setField(subject, "id", id);
        return subject;
    }

    // Builds a grade that already looks persisted
    public static Grade grade(Long id, Student student, Subject subject,
                              Integer value, LocalDate examDate) {
        Grade grade = new Grade(student, subject, value, examDate, null);
        ReflectionTestUtils.setField(grade, "id", id);
        return grade;
    }
}
