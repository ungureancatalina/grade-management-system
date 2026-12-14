package ro.tpjad.grades.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Uniform error body returned for every failed request.
 *
 * <p>Having one shape for all errors keeps the front end simple: it can always
 * read {@code message}, and show the per field entries when they are present.</p>
 *
 * @param timestamp  moment the error was produced
 * @param status     HTTP status code
 * @param error      short reason phrase
 * @param message    human readable explanation
 * @param path       request path that failed
 * @param fieldErrors field name to validation message, only for status 400
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    /**
     * Builds an error body without per field details.
     *
     * @param status  HTTP status code
     * @param error   short reason phrase
     * @param message human readable explanation
     * @param path    request path that failed
     * @return a populated error body stamped with the current time
     */
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(OffsetDateTime.now(), status, error, message, path, null);
    }
}
