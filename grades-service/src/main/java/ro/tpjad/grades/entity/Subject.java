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
 * A subject (course) that students can be graded on.
 *
 * <p>Mapped to the table {@code subjects}. The short {@code code} is unique and
 * is what the user interface and the reports service use to identify a subject
 * in a human readable way.</p>
 */
@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "teacher", nullable = false, length = 160)
    private String teacher;

    @Column(name = "credits", nullable = false)
    private Integer credits;

    @Column(name = "semester", nullable = false)
    private Integer semester;

    /** Grades recorded for this subject; removed together with the subject. */
    @OneToMany(mappedBy = "subject", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Grade> grades = new ArrayList<>();

    /** Required no-argument constructor used by Hibernate. */
    protected Subject() {
    }

    /**
     * Creates a subject with all business fields populated.
     *
     * @param code     unique short code, for example {@code TPJAD}
     * @param name     full name of the subject
     * @param teacher  name of the teacher holding the course
     * @param credits  number of ECTS credits, 1 to 30
     * @param semester semester in which the subject is taught, 1 or 2
     */
    public Subject(String code, String name, String teacher, Integer credits, Integer semester) {
        this.code = code;
        this.name = name;
        this.teacher = teacher;
        this.credits = credits;
        this.semester = semester;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }

    public Integer getCredits() {
        return credits;
    }

    public void setCredits(Integer credits) {
        this.credits = credits;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public List<Grade> getGrades() {
        return grades;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Subject subject)) {
            return false;
        }
        return id != null && id.equals(subject.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
