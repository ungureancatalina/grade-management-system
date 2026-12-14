package ro.tpjad.grades.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ro.tpjad.grades.entity.Student;

import java.util.List;
import java.util.Optional;

// Spring Data JPA repository for Student
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Looks a student up by e-mail, used to reject duplicates before insert
    Optional<Student> findByEmail(String email);

    // Looks a student up by faculty registration number
    Optional<Student> findByRegistrationNumber(String registrationNumber);

    // Case insensitive search over both names, backing the search box in the UI
    @Query("""
            select s from Student s
            where lower(s.firstName) like lower(concat('%', :term, '%'))
               or lower(s.lastName)  like lower(concat('%', :term, '%'))
            order by s.lastName, s.firstName
            """)
    List<Student> searchByName(@Param("term") String term);

    // Lists the students of one year of study
    List<Student> findByStudyYearOrderByLastNameAsc(Integer studyYear);
}
