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
import java.util.regex.Pattern;

/** Equivalent of {@code email:rfc,dns}: RFC-like format plus a domain that has MX/A records. */
@Documented
@Constraint(validatedBy = ValidEmail.ValidEmailValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidEmail {

    String message() default "O campo e-mail não contém um endereço de email válido.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class ValidEmailValidator implements ConstraintValidator<ValidEmail, String> {

        private static final Pattern FORMAT = Pattern.compile(
                "^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"
                        + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");

        private final EmailDomainChecker domainChecker;

        public ValidEmailValidator(EmailDomainChecker domainChecker) {
            this.domainChecker = domainChecker;
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (value == null || value.isBlank()) {
                return true;
            }
            return FORMAT.matcher(value).matches()
                    && domainChecker.acceptsMail(value.substring(value.indexOf('@') + 1));
        }
    }
}
