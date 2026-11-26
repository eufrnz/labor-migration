package br.com.labor.dtos.auth;

import br.com.labor.validator.PasswordsMatch;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@PasswordsMatch
public record ResetPasswordRequest(
        @NotBlank(message = "O campo token é obrigatório.")
        String token,

        @NotBlank(message = "O campo senha é obrigatório.")
        @Size(min = 8, max = 72, message = "A senha deve conter entre 8 e 72 caracteres.")
        String password,

        String passwordConfirmation) implements PasswordsMatch.WithConfirmation {
}
