package br.com.labor.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * @param dir       root directory for uploaded files
 * @param publicUrl public base URL of the API, used to build file URLs
 */
@Validated
@ConfigurationProperties(prefix = "labor.storage")
public record StorageProperties(@NotBlank String dir, @NotBlank String publicUrl) {
}
