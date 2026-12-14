package ro.tpjad.grades.exception;

// Thrown when a request names an entity that does not exist
public class ResourceNotFoundException extends RuntimeException {

    // Builds the exception with a message naming the type and the identifier
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with id " + id + " was not found");
    }

    // Builds the exception with a ready made message
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
