package br.com.labor.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Token settings. The secret comes from the {@code LABOR_JWT_SECRET} environment variable
 * and must have at least 32 characters (256 bits for HS256).
 *
 * @param refreshTtl           refresh token lifetime when "remember me" is off
 * @param rememberMeRefreshTtl refresh token lifetime when "remember me" is on
 */
@Validated
@ConfigurationProperties(prefix = "labor.jwt")
public record JwtProperties(
        @NotBlank @Size(min = 32) String secret,
        @NotBlank String issuer,
        @NotNull Duration accessTtl,
        @NotNull Duration refreshTtl,
        @NotNull Duration rememberMeRefreshTtl,
        @NotNull Duration wsTicketTtl) {
}
