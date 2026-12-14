package ro.tpjad.grades.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ro.tpjad.grades.dto.ApiError;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns the exceptions thrown anywhere in the service into clean JSON answers.
 *
 * <p>Without this class Spring would return its own default error page, which
 * is awkward to consume from React. Every handler here produces the same
 * {@link ApiError} shape.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handles a missing entity.
     *
     * @param exception the thrown exception
     * @param request   current request, used only for its path
     * @return HTTP 404 carrying the explanation
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException exception,
                                                   HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ApiError.of(HttpStatus.NOT_FOUND.value(), "Not Found",
                        exception.getMessage(), request.getRequestURI()));
    }

    /**
     * Handles a broken uniqueness rule.
     *
     * @param exception the thrown exception
     * @param request   current request, used only for its path
     * @return HTTP 409 carrying the explanation
     */
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiError> handleDuplicate(DuplicateResourceException exception,
                                                    HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
                ApiError.of(HttpStatus.CONFLICT.value(), "Conflict",
                        exception.getMessage(), request.getRequestURI()));
    }

    /**
     * Handles a payload that failed Bean Validation, collecting one message per
     * rejected field so the form can highlight the exact inputs.
     *
     * @param exception the validation failure raised by Spring
     * @param request   current request, used only for its path
     * @return HTTP 400 carrying a field name to message map
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException exception,
                                                     HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(fieldError ->
                fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage()));

        ApiError body = new ApiError(OffsetDateTime.now(), HttpStatus.BAD_REQUEST.value(),
                "Bad Request", "The submitted data is not valid",
                request.getRequestURI(), fieldErrors);
        return ResponseEntity.badRequest().body(body);
    }

    /**
     * Last resort handler, so an unexpected bug still produces valid JSON and
     * gets written to the log with its stack trace.
     *
     * @param exception the unexpected exception
     * @param request   current request, used only for its path
     * @return HTTP 500 with a neutral message
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception exception,
                                                     HttpServletRequest request) {
        LOG.error("Unexpected failure on {}", request.getRequestURI(), exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ApiError.of(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal Server Error",
                        "Unexpected error, please check the service logs", request.getRequestURI()));
    }
}
