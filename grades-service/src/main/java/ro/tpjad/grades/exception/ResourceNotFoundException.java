package ro.tpjad.grades.exception;

/**
 * Thrown when a request names an entity that does not exist.
 *
 * <p>Translated into HTTP 404 by {@link GlobalExceptionHandler}.</p>
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * Builds the exception with a message naming the type and the identifier.
     *
     * @param resource human readable type, for example {@code Student}
     * @param id       identifier that was not found
     */
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with id " + id + " was not found");
    }

    /**
     * Builds the exception with a ready made message.
     *
     * @param message text returned to the caller
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
