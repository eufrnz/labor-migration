package br.com.labor.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.media.Schema;
import java.util.ArrayList;
import java.util.Map;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Labor API", version = "1.0",
        description = "API do Labor. Erros seguem o RFC 7807 (application/problem+json); "
                + "erros de validação trazem a propriedade 'errors' com a mensagem por campo."))
@SecurityScheme(name = "bearer", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")
public class OpenApiConfig {

    /**
     * Response records always serialize every component, so all their properties are marked as required.
     * Properties that can be null are annotated with {@code @Schema(nullable = true)} in the DTO.
     * This keeps the generated TypeScript types exact.
     */
    @Bean
    OpenApiCustomizer responsePropertiesRequired() {
        return openApi -> {
            if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
                return;
            }
            openApi.getComponents().getSchemas().forEach(OpenApiConfig::requireAllIfResponse);
        };
    }

    @SuppressWarnings("rawtypes")
    private static void requireAllIfResponse(String name, Schema schema) {
        Map<String, Schema> properties = schema.getProperties();
        if (!name.endsWith("Response") || properties == null) {
            return;
        }
        schema.setRequired(new ArrayList<>(properties.keySet()));
    }
}
