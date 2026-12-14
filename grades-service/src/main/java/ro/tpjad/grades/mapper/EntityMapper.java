package ro.tpjad.grades.mapper;

import org.springframework.stereotype.Component;
import ro.tpjad.grades.dto.GradeResponse;
import ro.tpjad.grades.dto.StudentResponse;
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.entity.Grade;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.entity.Subject;

// Converts Hibernate entities into the records published by the REST API
@Component
public class EntityMapper {

    // Maps a student, taking the grade count from the caller because counting through the
    // lazy collection would issue an extra query per row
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

    // Maps a subject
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

    // The caller must have loaded both parents, otherwise reading them here hits
    // the database again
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
