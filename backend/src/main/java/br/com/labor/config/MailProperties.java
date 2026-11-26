package br.com.labor.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param from     sender address
 * @param frontUrl public URL of the Next.js app, used to build links in e-mails
 */
@Validated
@ConfigurationProperties(prefix = "labor.mail")
public record MailProperties(@NotBlank String from, @NotBlank String frontUrl) {
}
