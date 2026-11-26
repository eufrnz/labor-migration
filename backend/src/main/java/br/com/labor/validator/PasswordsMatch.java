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
import java.util.Objects;

/** Equivalent of Laravel's {@code confirmed} rule: {@code password} must equal {@code passwordConfirmation}. */
@Documented
@Constraint(validatedBy = PasswordsMatch.PasswordsMatchValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PasswordsMatch {

    String message() default "A confirmação para o campo senha não coincide.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /** Implemented by request DTOs that carry a password and its confirmation. */
    interface WithConfirmation {
        String password();

        String passwordConfirmation();
    }

    class PasswordsMatchValidator implements ConstraintValidator<PasswordsMatch, WithConfirmation> {
        @Override
        public boolean isValid(WithConfirmation value, ConstraintValidatorContext context) {
            if (value == null || value.password() == null || Objects.equals(value.password(), value.passwordConfirmation())) {
                return true;
            }
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("passwordConfirmation").addConstraintViolation();
            return false;
        }
    }
}
