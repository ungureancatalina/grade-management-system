package ro.tpjad.grades.dto;

// Representation of a subject returned by the REST API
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
