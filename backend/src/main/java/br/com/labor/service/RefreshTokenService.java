package br.com.labor.service;

import br.com.labor.security.AuthenticatedAccount;
import java.time.Instant;

/** Opaque refresh tokens with rotation and reuse detection. */
public interface RefreshTokenService {

    IssuedRefreshToken issue(AuthenticatedAccount account, boolean rememberMe);

    /**
     * Revokes the presented token and issues a new one for the same account. Presenting an already
     * revoked token is treated as theft: every token of the account is revoked.
     */
    Rotation rotate(String rawToken);

    void revoke(String rawToken);

    void revokeAll(AuthenticatedAccount account);

    record IssuedRefreshToken(String value, Instant expiresAt, boolean rememberMe) {
    }

    record Rotation(AuthenticatedAccount account, IssuedRefreshToken token) {
    }
}
