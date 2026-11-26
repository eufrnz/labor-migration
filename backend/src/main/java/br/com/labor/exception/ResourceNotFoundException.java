package br.com.labor.exception;

/**
 * Resource that does not exist or does not belong to the authenticated account.
 * Both cases answer 404 so that ids of other accounts cannot be probed (IDOR).
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
