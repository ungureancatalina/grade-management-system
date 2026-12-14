package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // Lists only the subjects one student actually has a grade in.
    // This is what a signed in student sees instead of the whole catalogue.
    @Query("""
            select distinct g.subject from Grade g
            where g.student.id = :studentId
            order by g.subject.name asc
            """)
    List<Subject> findByStudentId(@Param("studentId") Long studentId);
}
