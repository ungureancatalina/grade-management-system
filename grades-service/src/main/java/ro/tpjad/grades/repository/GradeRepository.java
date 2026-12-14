package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.tpjad.grades.entity.Grade;

import java.util.List;

/**
 * Spring Data JPA repository for {@link Grade}.
 *
 * <p>The listing queries use {@code join fetch} so that one single select
 * brings in the student and the subject too. Without it the mapper would
 * trigger one extra query per row, the classic N plus 1 problem.</p>
 */
public interface GradeRepository extends JpaRepository<Grade, Long> {

    /**
     * Loads every grade together with its parents, newest exam first.
     *
     * @return all grades, ready to be mapped without further queries
     */
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            order by g.examDate desc, g.id desc
            """)
    List<Grade> findAllDetailed();

    /**
     * Loads a single grade together with its parents.
     *
     * @param id identifier of the grade
     * @return a one element list, or an empty one when the id is unknown
     */
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            where g.id = :id
            """)
    List<Grade> findDetailedById(@Param("id") Long id);

    /**
     * Loads the grades of one student.
     *
     * @param studentId identifier of the student
     * @return that student's grades, newest exam first
     */
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            where g.student.id = :studentId
            order by g.examDate desc, g.id desc
            """)
    List<Grade> findByStudentIdDetailed(@Param("studentId") Long studentId);

    /**
     * Loads the grades recorded for one subject.
     *
     * @param subjectId identifier of the subject
     * @return that subject's grades, newest exam first
     */
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            where g.subject.id = :subjectId
            order by g.examDate desc, g.id desc
            """)
    List<Grade> findBySubjectIdDetailed(@Param("subjectId") Long subjectId);

    /**
     * Tells whether a student already has a mark for a subject, so that the
     * service can refuse a second one instead of silently duplicating it.
     *
     * @param studentId identifier of the student
     * @param subjectId identifier of the subject
     * @return {@code true} when such a grade exists
     */
    boolean existsByStudentIdAndSubjectId(Long studentId, Long subjectId);

    /**
     * Same check as above, ignoring one grade; used when updating an existing
     * row so that the row being edited does not clash with itself.
     *
     * @param studentId identifier of the student
     * @param subjectId identifier of the subject
     * @param excludedId grade that must be left out of the check
     * @return {@code true} when another grade already covers that pair
     */
    boolean existsByStudentIdAndSubjectIdAndIdNot(Long studentId, Long subjectId, Long excludedId);

    /**
     * Counts the grades attached to a student, used before deleting them.
     *
     * @param studentId identifier of the student
     * @return number of grades on record
     */
    long countByStudentId(Long studentId);

    /**
     * Counts the grades attached to a subject.
     *
     * @param subjectId identifier of the subject
     * @return number of grades on record
     */
    long countBySubjectId(Long subjectId);
}
