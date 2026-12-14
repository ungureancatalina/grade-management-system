package ro.tpjad.grades.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.tpjad.grades.dto.SubjectRequest;
import ro.tpjad.grades.dto.SubjectResponse;
import ro.tpjad.grades.entity.Subject;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.exception.ResourceNotFoundException;
import ro.tpjad.grades.mapper.EntityMapper;
import ro.tpjad.grades.repository.GradeRepository;
import ro.tpjad.grades.repository.SubjectRepository;

import java.util.Comparator;
import java.util.List;

// Business rules around subjects
@Service
@Transactional(readOnly = true)
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final EntityMapper mapper;

    // Constructor injection of the two repositories and the mapper
    public SubjectService(SubjectRepository subjectRepository,
                          GradeRepository gradeRepository,
                          EntityMapper mapper) {
        this.subjectRepository = subjectRepository;
        this.gradeRepository = gradeRepository;
        this.mapper = mapper;
    }

    // Lists every subject, sorted by name
    public List<SubjectResponse> findAll() {
        return subjectRepository.findAll().stream()
                .sorted(Comparator.comparing(Subject::getName))
                .map(this::withGradeCount)
                .toList();
    }

    // Loads one subject
    public SubjectResponse findById(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", id));
        return withGradeCount(subject);
    }

    // Lists the subjects one student has a grade in.
    // A signed in student is shown these instead of the whole catalogue.
    public List<SubjectResponse> findByStudent(Long studentId) {
        return subjectRepository.findByStudentId(studentId).stream()
                .map(this::withGradeCount)
                .toList();
    }

    // Searches subjects by a fragment of their name
    public List<SubjectResponse> searchByName(String term) {
        if (term == null || term.isBlank()) {
            return findAll();
        }
        return subjectRepository.findByNameContainingIgnoreCaseOrderByNameAsc(term.trim()).stream()
                .map(this::withGradeCount)
                .toList();
    }

    // Lists the subjects of one semester
    public List<SubjectResponse> findBySemester(Integer semester) {
        return subjectRepository.findBySemesterOrderByNameAsc(semester).stream()
                .map(this::withGradeCount)
                .toList();
    }

    // Creates a subject after checking that the code is free
    @Transactional
    public SubjectResponse create(SubjectRequest request) {
        String code = request.code().trim().toUpperCase();
        subjectRepository.findByCode(code).ifPresent(existing -> {
            throw new DuplicateResourceException("A subject with code " + code + " already exists");
        });

        Subject saved = subjectRepository.save(new Subject(
                code,
                request.name().trim(),
                request.teacher().trim(),
                request.credits(),
                request.semester()));
        return mapper.toSubjectResponse(saved, 0L);
    }

    // Updates every field of an existing subject
    @Transactional
    public SubjectResponse update(Long id, SubjectRequest request) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", id));

        String code = request.code().trim().toUpperCase();
        subjectRepository.findByCode(code)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException(
                            "A subject with code " + code + " already exists");
                });

        subject.setCode(code);
        subject.setName(request.name().trim());
        subject.setTeacher(request.teacher().trim());
        subject.setCredits(request.credits());
        subject.setSemester(request.semester());

        return withGradeCount(subjectRepository.save(subject));
    }

    // Deletes a subject together with the grades recorded for it
    @Transactional
    public void delete(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", id));
        subjectRepository.delete(subject);
    }

    // Adds the number of grades to a subject before mapping it
    private SubjectResponse withGradeCount(Subject subject) {
        return mapper.toSubjectResponse(subject, gradeRepository.countBySubjectId(subject.getId()));
    }
}
