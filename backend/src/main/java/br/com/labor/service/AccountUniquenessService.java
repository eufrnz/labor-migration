package br.com.labor.service;

import br.com.labor.models.AccountType;
import java.util.Optional;
import java.util.UUID;

/**
 * Unique-field checks shared by sign-up, profile updates and the live field validation.
 * Values must already be normalized (see {@link br.com.labor.util.Normalizer}).
 */
public interface AccountUniquenessService {

    enum UniqueField {
        EMAIL("e-mail", "email"),
        USERNAME("usuário", "username"),
        CPF("CPF", "cpf"),
        CNPJ("CNPJ", "cnpj"),
        PHONE("telefone", "phone");

        private final String label;
        private final String requestField;

        UniqueField(String label, String requestField) {
            this.label = label;
            this.requestField = requestField;
        }

        public String requestField() {
            return requestField;
        }

        /** Same text as Laravel's pt_BR "unique" message. */
        public String takenMessage() {
            return "O valor informado para o campo " + label + " já está em uso.";
        }
    }

    /** Returns the conflict message when the value is taken by another account of the same type. */
    Optional<String> conflict(AccountType type, UniqueField field, String value, UUID excludingAccountId);

    /** Throws 409 with the field name when the value is taken. */
    void assertAvailable(AccountType type, UniqueField field, String value, UUID excludingAccountId);
}
