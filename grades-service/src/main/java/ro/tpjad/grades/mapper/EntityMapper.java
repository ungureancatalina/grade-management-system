package ro.tpjad.grades.mapper;

import org.springframework.stereotype.Component;
import ro.tpjad.grades.dto.GradeResponse;
import ro.tpjad.grades.dto.StudentResponse;
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.entity.Grade;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.entity.Subject;

/**
 * Converts Hibernate entities into the records published by the REST API.
 *
 * <p>Written by hand instead of using MapStruct so that every field of the
 * contract is visible in one place, which also makes the documentation of the
 * API easier to keep honest.</p>
 */
@Component
public class EntityMapper {

    /**
     * Maps a student, taking the grade count from the caller because counting
     * through the lazy collection would issue an extra query per row.
     *
     * @param student    entity loaded from the database
     * @param gradeCount number of grades on record for that student
     * @return the API representation of the student
     */
    public StudentResponse toStudentResponse(Student student, long gradeCount) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getFullName(),
                student.getEmail(),
                student.getRegistrationNumber(),
                student.getStudyYear(),
                gradeCount);
    }

    /**
     * Maps a subject.
     *
     * @param subject    entity loaded from the database
     * @param gradeCount number of grades recorded for that subject
     * @return the API representation of the subject
     */
    public SubjectResponse toSubjectResponse(Subject subject, long gradeCount) {
        return new SubjectResponse(
                subject.getId(),
                subject.getCode(),
                subject.getName(),
                subject.getTeacher(),
                subject.getCredits(),
                subject.getSemester(),
                gradeCount);
    }

    /**
     * Maps a grade, flattening the student and the subject into the payload.
     * The caller must have loaded both associations, otherwise Hibernate would
     * hit the database again while this method reads them.
     *
     * @param grade entity loaded with {@code join fetch}
     * @return the API representation of the grade
     */
    public GradeResponse toGradeResponse(Grade grade) {
        Student student = grade.getStudent();
        Subject subject = grade.getSubject();
        return new GradeResponse(
                grade.getId(),
                student.getId(),
                student.getFullName(),
                subject.getId(),
                subject.getName(),
                subject.getCode(),
                subject.getCredits(),
                grade.getValue(),
                grade.getExamDate(),
                grade.getObservations(),
                grade.isPassing());
    }
}
