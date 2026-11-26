package br.com.labor.exception;

import java.util.Map;
import org.springframework.http.HttpStatus;

/** Business rule violation, with an HTTP status and optional per-field errors. */
public class BusinessException extends RuntimeException {

    private final HttpStatus status;
    private final transient Map<String, String> fieldErrors;

    public BusinessException(String message) {
        this(HttpStatus.UNPROCESSABLE_ENTITY, message, Map.of());
    }

    public BusinessException(HttpStatus status, String message) {
        this(status, message, Map.of());
    }

    public BusinessException(HttpStatus status, String message, Map<String, String> fieldErrors) {
        super(message);
        this.status = status;
        this.fieldErrors = Map.copyOf(fieldErrors);
    }

    /** Validation error bound to a single field (400). */
    public static BusinessException field(String field, String message) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message, Map.of(field, message));
    }

    /** Unique constraint checked by the service (409 with the field that conflicts). */
    public static BusinessException conflict(String field, String message) {
        return new BusinessException(HttpStatus.CONFLICT, message, Map.of(field, message));
    }

    public HttpStatus getStatus() {
        return status;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}
