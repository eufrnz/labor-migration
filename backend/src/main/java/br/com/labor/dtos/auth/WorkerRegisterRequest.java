package br.com.labor.dtos.auth;

import br.com.labor.validator.Cpf;
import br.com.labor.validator.PasswordsMatch;
import br.com.labor.validator.Phone;
import br.com.labor.validator.ValidEmail;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Worker sign-up (legacy RegisteredUserController@store rules). */
@PasswordsMatch
@Schema(example = """
        {"name":"Maria Silva","username":"@maria","email":"maria@gmail.com","cpf":"529.982.247-25",
         "phone":"(11) 98765-4321","birthDate":"15/03/1998","password":"segredo123","passwordConfirmation":"segredo123"}""")
public record WorkerRegisterRequest(
        @NotBlank(message = "O campo nome completo é obrigatório.")
        @Size(max = 100, message = "O campo nome completo não pode conter mais de 100 caracteres.")
        String name,

        @NotBlank(message = "O campo usuário é obrigatório.")
        @Size(max = 50, message = "O campo usuário não pode conter mais de 50 caracteres.")
        @Pattern(regexp = "^@?[A-Za-z0-9._]+$", message = "O usuário pode conter apenas letras, números, ponto e sublinhado.")
        String username,

        @NotBlank(message = "O campo e-mail é obrigatório.")
        @Size(max = 100, message = "O campo e-mail não pode conter mais de 100 caracteres.")
        @ValidEmail
        String email,

        @NotBlank(message = "O campo CPF é obrigatório.")
        @Cpf
        String cpf,

        @NotBlank(message = "O campo telefone é obrigatório.")
        @Phone
        String phone,

        @NotNull(message = "O campo data de nascimento é obrigatório.")
        @Past(message = "A data de nascimento deve ser uma data passada.")
        @JsonFormat(pattern = "dd/MM/yyyy")
        @Schema(type = "string", example = "15/03/1998")
        LocalDate birthDate,

        @NotBlank(message = "O campo senha é obrigatório.")
        @Size(min = 8, max = 72, message = "A senha deve conter entre 8 e 72 caracteres.")
        String password,

        String passwordConfirmation) implements PasswordsMatch.WithConfirmation {
}
