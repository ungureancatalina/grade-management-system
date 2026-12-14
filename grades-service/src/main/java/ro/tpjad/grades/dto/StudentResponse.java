package ro.tpjad.grades.dto;

/**
 * Representation of a student returned by the REST API.
 *
 * <p>Kept separate from the entity so that Hibernate associations are never
 * serialised by accident and the JSON contract can evolve on its own.</p>
 *
 * @param id                 database identifier
 * @param firstName          given name
 * @param lastName           family name
 * @param fullName           first and last name joined, convenient for the UI
 * @param email              e-mail address
 * @param registrationNumber faculty registration number
 * @param studyYear          year of study
 * @param gradeCount         how many grades the student has on record
 */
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
