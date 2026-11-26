package br.com.labor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.labor.support.AllServicesMocked;
import br.com.labor.support.ControllerTest;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Exports the OpenAPI document to target/openapi.json. The front end generates its API types from it
 * ({@code npm run api:types}), so a contract change breaks the front-end build instead of production.
 */
@ControllerTest
class OpenApiExportTest extends AllServicesMocked {

    @Autowired
    private MockMvc mvc;

    @Test
    void exportsOpenApiDocument() throws Exception {
        String json = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(json).contains("\"/api/auth/workers/register\"");
        Path target = Path.of("target", "openapi.json");
        Files.createDirectories(target.getParent());
        Files.writeString(target, json, StandardCharsets.UTF_8);
    }
}
