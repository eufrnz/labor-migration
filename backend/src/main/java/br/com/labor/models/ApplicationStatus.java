package br.com.labor.models;

/**
 * Company decision about an application. Legacy equivalents: candidatura status "1" (pending),
 * a row in {@code candidatos_curtidos} (approved) and status "0" (rejected).
 */
public enum ApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED
}
