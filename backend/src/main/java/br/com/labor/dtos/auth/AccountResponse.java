package br.com.labor.dtos.auth;

import br.com.labor.models.AccountType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.UUID;

/**
 * Logged account summary. Never carries the password hash (the legacy app logged the whole
 * user object — FIX S14).
 *
 * @param pictureUrl worker photo or company logo; {@code null} shows the default avatar
 */
public record AccountResponse(
        UUID id,
        AccountType type,
        String name,
        String email,
        @Schema(nullable = true) String pictureUrl,
        boolean onboardingCompleted) {
}
