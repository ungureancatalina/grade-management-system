package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.tpjad.grades.entity.Subject;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Subject}.
 */
public interface SubjectRepository extends JpaRepository<Subject, Long> {

    /**
     * Finds a subject by its unique short code.
     *
     * @param code code to look for, for example {@code TPJAD}
     * @return the matching subject, or an empty optional
     */
    Optional<Subject> findByCode(String code);

    /**
     * Lists the subjects taught in one semester.
     *
     * @param semester semester to filter on, 1 or 2
     * @return subjects of that semester, ordered by name
     */
    List<Subject> findBySemesterOrderByNameAsc(Integer semester);

    /**
     * Case insensitive search over the subject name.
     *
     * @param term fragment typed by the user
     * @return subjects whose name contains the term
     */
    List<Subject> findByNameContainingIgnoreCaseOrderByNameAsc(String term);
}
