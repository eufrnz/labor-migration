package br.com.labor.validator;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Valid CNPJ (masked or digits only). Null/blank is accepted: combine with @NotBlank. */
@Documented
@Constraint(validatedBy = Cnpj.CnpjValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Cnpj {

    String message() default "O CNPJ informado é inválido.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class CnpjValidator implements ConstraintValidator<Cnpj, String> {
        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            return value == null || value.isBlank() || BrazilianDocuments.isValidCnpj(value);
        }
    }
}
