package br.com.labor.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Pattern;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Phone in {@code (99) 99999-9999} or {@code (99) 9999-9999} format (same regex as the legacy app). */
@Documented
@Pattern(regexp = Phone.REGEX)
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface Phone {

    String REGEX = "^\\(\\d{2}\\) \\d{4,5}-\\d{4}$";

    String message() default "O telefone deve estar no formato (99) 99999-9999.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
