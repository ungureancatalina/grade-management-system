package ro.tpjad.grades.dto;

/**
 * Representation of a subject returned by the REST API.
 *
 * @param id         database identifier
 * @param code       unique short code
 * @param name       full name of the subject
 * @param teacher    teacher holding the course
 * @param credits    number of credits
 * @param semester   semester in which it is taught
 * @param gradeCount how many grades were recorded for it
 */
public record SubjectResponse(
        Long id,
        String code,
        String name,
        String teacher,
        Integer credits,
        Integer semester,
        long gradeCount
) {
}
