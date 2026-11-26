package br.com.labor.dtos.auth;

import java.time.Instant;

/**
 * Tokens returned by sign-up, login and refresh. The Next.js BFF stores both in httpOnly cookies.
 *
 * @param rememberMe when {@code false} the front end keeps the refresh token in a session cookie
 */
public record AuthResponse(
        String accessToken,
        long accessTokenExpiresIn,
        String refreshToken,
        Instant refreshTokenExpiresAt,
        boolean rememberMe,
        AccountResponse account) {
}
