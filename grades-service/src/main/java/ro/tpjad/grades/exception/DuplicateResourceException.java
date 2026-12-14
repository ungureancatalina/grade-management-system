package ro.tpjad.grades.exception;

/**
 * Thrown when saving would break a uniqueness rule, for example two students
 * with the same e-mail or two grades for the same student and subject.
 *
 * <p>Translated into HTTP 409 by {@link GlobalExceptionHandler}.</p>
 */
public class DuplicateResourceException extends RuntimeException {

    /**
     * Builds the exception with a ready made message.
     *
     * @param message text returned to the caller
     */
    public DuplicateResourceException(String message) {
        super(message);
    }
}
