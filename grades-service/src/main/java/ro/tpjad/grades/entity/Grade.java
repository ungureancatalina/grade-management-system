package ro.tpjad.grades.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A single mark awarded to a student for a subject.
 *
 * <p>Mapped to the table {@code grades}. The row carries two foreign keys, so a
 * grade is always attached to exactly one student and one subject. Both
 * associations are lazy; the mapper fetches the parents explicitly when it
 * needs their names for the response payload.</p>
 */
@Entity
@Table(name = "grades")
public class Grade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    /** The mark itself, on the Romanian 1 to 10 scale. */
    @Column(name = "grade_value", nullable = false)
    private Integer value;

    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;

    @Column(name = "observations", length = 255)
    private String observations;

    /** Required no-argument constructor used by Hibernate. */
    protected Grade() {
    }

    /**
     * Creates a grade linking a student to a subject.
     *
     * @param student      the graded student, already persisted
     * @param subject      the subject the mark belongs to, already persisted
     * @param value        mark between 1 and 10
     * @param examDate     day the exam was taken
     * @param observations free text note, may be {@code null}
     */
    public Grade(Student student, Subject subject, Integer value,
                 LocalDate examDate, String observations) {
        this.student = student;
        this.subject = subject;
        this.value = value;
        this.examDate = examDate;
        this.observations = observations;
    }

    /**
     * Tells whether the mark is a passing one.
     *
     * @return {@code true} when the value is 5 or higher
     */
    public boolean isPassing() {
        return value != null && value >= 5;
    }

    public Long getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public String getObservations() {
        return observations;
    }

    public void setObservations(String observations) {
        this.observations = observations;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Grade grade)) {
            return false;
        }
        return id != null && id.equals(grade.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
