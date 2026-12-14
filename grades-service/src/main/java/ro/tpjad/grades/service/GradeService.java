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

/**
 * Business rules around grades.
 *
 * <p>This is the part of the service the reports module depends on: the two
 * read endpoints exposed here are the HTTP contract it consumes over the
 * network. Only one mark per student and subject is accepted, which is the
 * rule that makes a per subject average meaningful.</p>
 */
@Service
@Transactional(readOnly = true)
public class GradeService {

    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final EntityMapper mapper;

    /**
     * Constructor injection of the three repositories and the mapper.
     *
     * @param gradeRepository   access to the {@code grades} table
     * @param studentRepository used to resolve and validate the student
     * @param subjectRepository used to resolve and validate the subject
     * @param mapper            entity to DTO conversion
     */
    public GradeService(GradeRepository gradeRepository,
                        StudentRepository studentRepository,
                        SubjectRepository subjectRepository,
                        EntityMapper mapper) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.mapper = mapper;
    }

    /**
     * Lists every grade in the system, newest exam first.
     *
     * @return all grades as API representations
     */
    public List<GradeResponse> findAll() {
        return gradeRepository.findAllDetailed().stream()
                .map(mapper::toGradeResponse)
                .toList();
    }

    /**
     * Loads one grade.
     *
     * @param id identifier of the grade
     * @return the grade as an API representation
     * @throws ResourceNotFoundException when no grade has that id
     */
    public GradeResponse findById(Long id) {
        return gradeRepository.findDetailedById(id).stream()
                .findFirst()
                .map(mapper::toGradeResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", id));
    }

    /**
     * Lists the grades of one student. Consumed by the reports service to
     * compute averages, and by the student detail page of the UI.
     *
     * @param studentId identifier of the student
     * @return that student's grades
     * @throws ResourceNotFoundException when no student has that id
     */
    public List<GradeResponse> findByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", studentId);
        }
        return gradeRepository.findByStudentIdDetailed(studentId).stream()
                .map(mapper::toGradeResponse)
                .toList();
    }

    /**
     * Lists the grades recorded for one subject.
     *
     * @param subjectId identifier of the subject
     * @return that subject's grades
     * @throws ResourceNotFoundException when no subject has that id
     */
    public List<GradeResponse> findBySubject(Long subjectId) {
        if (!subjectRepository.existsById(subjectId)) {
            throw new ResourceNotFoundException("Subject", subjectId);
        }
        return gradeRepository.findBySubjectIdDetailed(subjectId).stream()
                .map(mapper::toGradeResponse)
                .toList();
    }

    /**
     * Awards a grade to a student for a subject.
     *
     * <p>Both identifiers are resolved first, so a payload pointing at a
     * missing student or subject fails with 404 rather than with a foreign key
     * error from PostgreSQL.</p>
     *
     * @param request validated payload
     * @return the stored grade, with its generated identifier
     * @throws ResourceNotFoundException  when the student or the subject is unknown
     * @throws DuplicateResourceException when that pair already has a grade
     */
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

    /**
     * Replaces an existing grade, allowing the student or the subject to be
     * corrected as well as the mark itself.
     *
     * @param id      identifier of the grade to update
     * @param request validated payload
     * @return the updated grade
     * @throws ResourceNotFoundException  when the grade, student or subject is unknown
     * @throws DuplicateResourceException when the new pair clashes with another grade
     */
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

    /**
     * Deletes one grade.
     *
     * @param id identifier of the grade to delete
     * @throws ResourceNotFoundException when no grade has that id
     */
    @Transactional
    public void delete(Long id) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade", id));
        gradeRepository.delete(grade);
    }
}
