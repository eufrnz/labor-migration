package br.com.labor.dtos.auth;

import br.com.labor.validator.Cnpj;
import br.com.labor.validator.PasswordsMatch;
import br.com.labor.validator.Phone;
import br.com.labor.validator.ValidEmail;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Company sign-up (legacy RegisteredEnterpriseController@store rules). */
@PasswordsMatch
@Schema(example = """
        {"name":"Bar do Zé","industry":"Bar","email":"contato@bardoze.com.br","cnpj":"11.222.333/0001-81",
         "phone":"(11) 3333-4444","password":"segredo123","passwordConfirmation":"segredo123"}""")
public record CompanyRegisterRequest(
        @NotBlank(message = "O campo nome da empresa é obrigatório.")
        @Size(max = 100, message = "O campo nome da empresa não pode conter mais de 100 caracteres.")
        String name,

        @NotBlank(message = "O campo ramo é obrigatório.")
        @Size(max = 100, message = "O campo ramo não pode conter mais de 100 caracteres.")
        String industry,

        @NotBlank(message = "O campo e-mail é obrigatório.")
        @Size(max = 100, message = "O campo e-mail não pode conter mais de 100 caracteres.")
        @ValidEmail
        String email,

        @NotBlank(message = "O campo CNPJ é obrigatório.")
        @Cnpj
        String cnpj,

        @NotBlank(message = "O campo telefone é obrigatório.")
        @Phone
        String phone,

        @NotBlank(message = "O campo senha é obrigatório.")
        @Size(min = 8, max = 72, message = "A senha deve conter entre 8 e 72 caracteres.")
        String password,

        String passwordConfirmation) implements PasswordsMatch.WithConfirmation {
}
