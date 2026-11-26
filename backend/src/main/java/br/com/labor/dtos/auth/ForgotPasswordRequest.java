package br.com.labor.dtos.auth;

import br.com.labor.models.AccountType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ForgotPasswordRequest(
        @NotBlank(message = "O campo e-mail é obrigatório.")
        @Email(message = "O campo e-mail não contém um endereço de email válido.")
        String email,

        @NotNull(message = "O campo tipo de conta é obrigatório.")
        AccountType accountType) {
}
