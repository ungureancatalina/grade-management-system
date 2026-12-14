package ro.tpjad.grades.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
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

import java.util.List;

// Business rules around grades
@Service
@Transactional(readOnly = true)
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final EntityMapper mapper;

    // Constructor injection of the three repositories and the mapper
    public GradeService(GradeRepository gradeRepository,
                        StudentRepository studentRepository,
                        SubjectRepository subjectRepository,
                        EntityMapper mapper) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.mapper = mapper;
    }

    // Lists every grade in the system, newest exam first
    public List<GradeResponse> findAll() {
        return gradeRepository.findAllDetailed().stream()
                .map(mapper::toGradeResponse)
                .toList();
    }

    // Loads one grade
    public GradeResponse findById(Long id) {
        return gradeRepository.findDetailedById(id).stream()
                .findFirst()
                .map(mapper::toGradeResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", id));
    }

    // Lists the grades of one student
    public List<GradeResponse> findByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", studentId);
        }
        return gradeRepository.findByStudentIdDetailed(studentId).stream()
                .map(mapper::toGradeResponse)
                .toList();
    }

    // Lists the grades recorded for one subject
    public List<GradeResponse> findBySubject(Long subjectId) {
        if (!subjectRepository.existsById(subjectId)) {
            throw new ResourceNotFoundException("Subject", subjectId);
        }
        return gradeRepository.findBySubjectIdDetailed(subjectId).stream()
                .map(mapper::toGradeResponse)
                .toList();
    }

    // Awards a grade to a student for a subject.
    // Both ids are resolved first, so a bad payload fails with 404 instead of a
    // foreign key error from PostgreSQL.
    @Transactional
    public GradeResponse create(GradeRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.studentId()));
        Subject subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject", request.subjectId()));

        if (gradeRepository.existsByStudentIdAndSubjectId(student.getId(), subject.getId())) {
            throw new DuplicateResourceException(
                    "Student " + student.getFullName() + " already has a grade for " + subject.getName());
        }

        Grade saved = gradeRepository.save(new Grade(
                student, subject, request.value(), request.examDate(), request.observations()));
        return mapper.toGradeResponse(saved);
    }

    // Replaces an existing grade, allowing the student or the subject to be corrected as
    // well as the mark itself
    @Transactional
    public GradeResponse update(Long id, GradeRequest request) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", id));
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.studentId()));
        Subject subject = subjectRepository.findById(request.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject", request.subjectId()));

        if (gradeRepository.existsByStudentIdAndSubjectIdAndIdNot(
                student.getId(), subject.getId(), id)) {
            throw new DuplicateResourceException(
                    "Student " + student.getFullName() + " already has a grade for " + subject.getName());
        }

        grade.setStudent(student);
        grade.setSubject(subject);
        grade.setValue(request.value());
        grade.setExamDate(request.examDate());
        grade.setObservations(request.observations());

        return mapper.toGradeResponse(gradeRepository.save(grade));
    }

    // Deletes one grade
    @Transactional
    public void delete(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", id));
        gradeRepository.delete(grade);
    }
}
