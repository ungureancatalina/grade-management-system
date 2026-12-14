package ro.tpjad.grades.dto;

// Representation of a student returned by the REST API
public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String registrationNumber,
        Integer studyYear,
        long gradeCount
) {
}
