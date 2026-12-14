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

/**
 * Business rules around subjects.
 */
@Service
@Transactional(readOnly = true)
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final GradeRepository gradeRepository;
    private final EntityMapper mapper;

    /**
     * Constructor injection of the two repositories and the mapper.
     *
     * @param subjectRepository access to the {@code subjects} table
     * @param gradeRepository   used only to count the grades of a subject
     * @param mapper            entity to DTO conversion
     */
    public SubjectService(SubjectRepository subjectRepository,
                          GradeRepository gradeRepository,
                          EntityMapper mapper) {
        this.subjectRepository = subjectRepository;
        this.gradeRepository = gradeRepository;
        this.mapper = mapper;
    }

    /**
     * Lists every subject, sorted by name.
     *
     * @return all subjects as API representations
     */
    public List<SubjectResponse> findAll() {
        return subjectRepository.findAll().stream()
                .sorted(Comparator.comparing(Subject::getName))
                .map(this::withGradeCount)
                .toList();
    }

    /**
     * Loads one subject.
     *
     * @param id identifier of the subject
     * @return the subject as an API representation
     * @throws ResourceNotFoundException when no subject has that id
     */
    public SubjectResponse findById(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", id));
        return withGradeCount(subject);
    }

    /**
     * Searches subjects by a fragment of their name. A blank term returns the
     * whole list.
     *
     * @param term fragment typed in the search box
     * @return matching subjects as API representations
     */
    public List<SubjectResponse> searchByName(String term) {
        if (term == null || term.isBlank()) {
            return findAll();
        }
        return subjectRepository.findByNameContainingIgnoreCaseOrderByNameAsc(term.trim()).stream()
                .map(this::withGradeCount)
                .toList();
    }

    /**
     * Lists the subjects of one semester.
     *
     * @param semester semester to filter on, 1 or 2
     * @return matching subjects as API representations
     */
    public List<SubjectResponse> findBySemester(Integer semester) {
        return subjectRepository.findBySemesterOrderByNameAsc(semester).stream()
                .map(this::withGradeCount)
                .toList();
    }

    /**
     * Creates a subject after checking that the code is free.
     *
     * @param request validated payload
     * @return the stored subject, with its generated identifier
     * @throws DuplicateResourceException when the code is already used
     */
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

    /**
     * Updates every field of an existing subject.
     *
     * @param id      identifier of the subject to update
     * @param request validated payload
     * @return the updated subject
     * @throws ResourceNotFoundException  when no subject has that id
     * @throws DuplicateResourceException when the new code belongs to another subject
     */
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

    /**
     * Deletes a subject together with the grades recorded for it.
     *
     * @param id identifier of the subject to delete
     * @throws ResourceNotFoundException when no subject has that id
     */
    @Transactional
    public void delete(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject", id));
        subjectRepository.delete(subject);
    }

    /**
     * Adds the number of grades to a subject before mapping it.
     *
     * @param subject entity to map
     * @return the API representation including the grade count
     */
    private SubjectResponse withGradeCount(Subject subject) {
        return mapper.toSubjectResponse(subject, gradeRepository.countBySubjectId(subject.getId()));
    }
}
