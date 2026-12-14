package ro.tpjad.grades.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.tpjad.grades.dto.StudentRequest;
import ro.tpjad.grades.dto.StudentResponse;
import ro.tpjad.grades.entity.Student;
import ro.tpjad.grades.exception.DuplicateResourceException;
import ro.tpjad.grades.exception.ResourceNotFoundException;
import ro.tpjad.grades.mapper.EntityMapper;
import ro.tpjad.grades.repository.GradeRepository;
import ro.tpjad.grades.repository.StudentRepository;

import java.util.Comparator;
import java.util.List;

/**
 * Business rules around students.
 *
 * <p>The controller delegates everything here, so the rules can be unit tested
 * with mocked repositories and no Spring context at all.</p>
 */
@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final GradeRepository gradeRepository;
    private final EntityMapper mapper;

    /**
     * Constructor injection, which is what makes the Mockito tests possible.
     *
     * @param studentRepository access to the {@code students} table
     * @param gradeRepository   used only to count the grades of a student
     * @param mapper            entity to DTO conversion
     */
    public StudentService(StudentRepository studentRepository,
                          GradeRepository gradeRepository,
                          EntityMapper mapper) {
        this.studentRepository = studentRepository;
        this.gradeRepository = gradeRepository;
        this.mapper = mapper;
    }

    /**
     * Lists every student, sorted by family name then given name.
     *
     * @return all students as API representations
     */
    public List<StudentResponse> findAll() {
        return studentRepository.findAll().stream()
                .sorted(Comparator.comparing(Student::getLastName)
                        .thenComparing(Student::getFirstName))
                .map(this::withGradeCount)
                .toList();
    }

    /**
     * Loads one student.
     *
     * @param id identifier of the student
     * @return the student as an API representation
     * @throws ResourceNotFoundException when no student has that id
     */
    public StudentResponse findById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        return withGradeCount(student);
    }

    /**
     * Searches students by a fragment of their first or last name. An empty or
     * blank term is treated as no filter and returns the whole list.
     *
     * @param term fragment typed in the search box
     * @return matching students as API representations
     */
    public List<StudentResponse> searchByName(String term) {
        if (term == null || term.isBlank()) {
            return findAll();
        }
        return studentRepository.searchByName(term.trim()).stream()
                .map(this::withGradeCount)
                .toList();
    }

    /**
     * Lists the students of one year of study.
     *
     * @param studyYear year to filter on
     * @return matching students as API representations
     */
    public List<StudentResponse> findByStudyYear(Integer studyYear) {
        return studentRepository.findByStudyYearOrderByLastNameAsc(studyYear).stream()
                .map(this::withGradeCount)
                .toList();
    }

    /**
     * Creates a student after checking that neither the e-mail nor the
     * registration number is already taken.
     *
     * @param request validated payload
     * @return the stored student, with its generated identifier
     * @throws DuplicateResourceException when e-mail or registration number exists
     */
    @Transactional
    public StudentResponse create(StudentRequest request) {
        studentRepository.findByEmail(request.email()).ifPresent(existing -> {
            throw new DuplicateResourceException(
                    "A student with e-mail " + request.email() + " already exists");
        });
        studentRepository.findByRegistrationNumber(request.registrationNumber()).ifPresent(existing -> {
            throw new DuplicateResourceException(
                    "A student with registration number " + request.registrationNumber() + " already exists");
        });

        Student saved = studentRepository.save(new Student(
                request.firstName().trim(),
                request.lastName().trim(),
                request.email().trim().toLowerCase(),
                request.registrationNumber().trim().toUpperCase(),
                request.studyYear()));
        return mapper.toStudentResponse(saved, 0L);
    }

    /**
     * Updates every field of an existing student. The uniqueness checks ignore
     * the student being edited, so saving a form without changes is allowed.
     *
     * @param id      identifier of the student to update
     * @param request validated payload
     * @return the updated student
     * @throws ResourceNotFoundException  when no student has that id
     * @throws DuplicateResourceException when the new e-mail or number belongs to someone else
     */
    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));

        String email = request.email().trim().toLowerCase();
        studentRepository.findByEmail(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException(
                            "A student with e-mail " + email + " already exists");
                });

        String registrationNumber = request.registrationNumber().trim().toUpperCase();
        studentRepository.findByRegistrationNumber(registrationNumber)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException(
                            "A student with registration number " + registrationNumber + " already exists");
                });

        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(email);
        student.setRegistrationNumber(registrationNumber);
        student.setStudyYear(request.studyYear());

        return withGradeCount(studentRepository.save(student));
    }

    /**
     * Deletes a student and, through the cascade on the entity, every grade
     * that was awarded to them.
     *
     * @param id identifier of the student to delete
     * @throws ResourceNotFoundException when no student has that id
     */
    @Transactional
    public void delete(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
        studentRepository.delete(student);
    }

    /**
     * Adds the number of grades to a student before mapping it.
     *
     * @param student entity to map
     * @return the API representation including the grade count
     */
    private StudentResponse withGradeCount(Student student) {
        return mapper.toStudentResponse(student, gradeRepository.countByStudentId(student.getId()));
    }
}
