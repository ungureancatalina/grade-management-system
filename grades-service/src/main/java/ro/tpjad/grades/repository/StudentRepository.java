package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.tpjad.grades.entity.Student;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link Student}.
 *
 * <p>Spring generates the implementation at startup, so only the queries that
 * go beyond the inherited CRUD methods are declared here.</p>
 */
public interface StudentRepository extends JpaRepository<Student, Long> {

    /**
     * Looks a student up by e-mail, used to reject duplicates before insert.
     *
     * @param email address to look for, compared exactly
     * @return the matching student, or an empty optional
     */
    Optional<Student> findByEmail(String email);

    /**
     * Looks a student up by faculty registration number.
     *
     * @param registrationNumber number to look for
     * @return the matching student, or an empty optional
     */
    Optional<Student> findByRegistrationNumber(String registrationNumber);

    /**
     * Case insensitive search over both names, backing the search box in the UI.
     *
     * @param term fragment typed by the user, matched anywhere in the name
     * @return every student whose first or last name contains the term
     */
    @Query("""
            select s from Student s
            where lower(s.firstName) like lower(concat('%', :term, '%'))
               or lower(s.lastName)  like lower(concat('%', :term, '%'))
            order by s.lastName, s.firstName
            """)
    List<Student> searchByName(@Param("term") String term);

    /**
     * Lists the students of one year of study.
     *
     * @param studyYear year to filter on
     * @return students in that year, ordered by family name
     */
    List<Student> findByStudyYearOrderByLastNameAsc(Integer studyYear);
}
