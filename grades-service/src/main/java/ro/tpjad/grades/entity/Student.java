package ro.tpjad.grades.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A student enrolled in the faculty.
 *
 * <p>Mapped by Hibernate to the table {@code students}. The e-mail address is
 * unique, so it also acts as a natural business key: trying to save a second
 * student with the same address fails at database level and is translated into
 * an HTTP 409 by the service layer.</p>
 */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "first_name", nullable = false, length = 80)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 80)
    private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 160)
    private String email;

    @Column(name = "registration_number", nullable = false, unique = true, length = 20)
    private String registrationNumber;

    @Column(name = "study_year", nullable = false)
    private Integer studyYear;

    /**
     * Grades awarded to this student. Deleting a student deletes their grades
     * as well ({@code orphanRemoval}), because a grade cannot exist on its own.
     * Loaded lazily so that listing students never drags the whole grade table
     * into memory.
     */
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Grade> grades = new ArrayList<>();

    /** Required no-argument constructor used by Hibernate when hydrating rows. */
    protected Student() {
    }

    /**
     * Creates a student with all business fields populated.
     *
     * @param firstName          given name, never blank
     * @param lastName           family name, never blank
     * @param email              unique e-mail address
     * @param registrationNumber unique faculty registration number
     * @param studyYear          year of study, 1 to 6
     */
    public Student(String firstName, String lastName, String email,
                   String registrationNumber, Integer studyYear) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.registrationNumber = registrationNumber;
        this.studyYear = studyYear;
    }

    /**
     * Convenience accessor used by the REST layer and by the search endpoint.
     *
     * @return first and last name joined by a single space
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public Integer getStudyYear() {
        return studyYear;
    }

    public void setStudyYear(Integer studyYear) {
        this.studyYear = studyYear;
    }

    public List<Grade> getGrades() {
        return grades;
    }

    /**
     * Two students are the same when they share a persisted identifier.
     * Transient instances are only equal to themselves.
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student student)) {
            return false;
        }
        return id != null && id.equals(student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
