package br.com.labor.dtos.validation;

import br.com.labor.models.AccountType;
import jakarta.validation.constraints.NotNull;

/** Live validation of one sign-up field (legacy POST /api/validate-field). */
public record FieldValidationRequest(
        @NotNull(message = "O campo field é obrigatório.") ValidatableField field,
        String value,
        @NotNull(message = "O campo accountType é obrigatório.") AccountType accountType) {

    public enum ValidatableField {
        EMAIL, USERNAME, CPF, CNPJ, PHONE
    }
}
