package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tpjad.grades.entity.Subject;

import java.util.List;
import java.util.Optional;

// Spring Data JPA repository for Subject
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    // Finds a subject by its unique short code
    Optional<Subject> findByCode(String code);

    // Lists the subjects taught in one semester
    List<Subject> findBySemesterOrderByNameAsc(Integer semester);

    // Case insensitive search over the subject name
    List<Subject> findByNameContainingIgnoreCaseOrderByNameAsc(String term);
}
