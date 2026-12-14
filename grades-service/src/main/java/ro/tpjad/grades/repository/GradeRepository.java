package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.tpjad.grades.entity.Grade;

import java.util.List;

// Spring Data JPA repository for Grade.
// The listing queries use join fetch, so one select brings the student and the
// subject along too, instead of one extra query per row.
public interface GradeRepository extends JpaRepository<Grade, Long> {

    // Loads every grade together with its parents, newest exam first
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            order by g.examDate desc, g.id desc
            """)
    List<Grade> findAllDetailed();

    // Loads a single grade together with its parents
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            where g.id = :id
            """)
    List<Grade> findDetailedById(@Param("id") Long id);

    // Loads the grades of one student
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            where g.student.id = :studentId
            order by g.examDate desc, g.id desc
            """)
    List<Grade> findByStudentIdDetailed(@Param("studentId") Long studentId);

    // Loads the grades recorded for one subject
    @Query("""
            select g from Grade g
            join fetch g.student
            join fetch g.subject
            where g.subject.id = :subjectId
            order by g.examDate desc, g.id desc
            """)
    List<Grade> findBySubjectIdDetailed(@Param("subjectId") Long subjectId);

    // Tells whether a student already has a mark for a subject, so that the service can
    // refuse a second one instead of silently duplicating it
    boolean existsByStudentIdAndSubjectId(Long studentId, Long subjectId);

    // Same check as above, ignoring one grade; used when updating an existing row so that
    // the row being edited does not clash with itself
    boolean existsByStudentIdAndSubjectIdAndIdNot(Long studentId, Long subjectId, Long excludedId);

    // Counts the grades attached to a student, used before deleting them
    long countByStudentId(Long studentId);

    // Counts the grades attached to a subject
    long countBySubjectId(Long subjectId);
}
