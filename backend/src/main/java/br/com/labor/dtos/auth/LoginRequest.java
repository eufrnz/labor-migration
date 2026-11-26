package br.com.labor.dtos.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(example = "{\"email\":\"maria@gmail.com\",\"password\":\"segredo123\",\"rememberMe\":true}")
public record LoginRequest(
        @NotBlank(message = "O campo e-mail é obrigatório.")
        @Email(message = "O campo e-mail não contém um endereço de email válido.")
        String email,

        @NotBlank(message = "O campo senha é obrigatório.")
        String password,

        boolean rememberMe) {
}
