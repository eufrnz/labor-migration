package br.com.labor.service.impl;

import br.com.labor.dtos.validation.FieldValidationRequest;
import br.com.labor.dtos.validation.FieldValidationRequest.ValidatableField;
import br.com.labor.dtos.validation.FieldValidationResponse;
import br.com.labor.service.AccountUniquenessService;
import br.com.labor.service.AccountUniquenessService.UniqueField;
import br.com.labor.service.FieldValidationService;
import br.com.labor.service.RateLimiter;
import br.com.labor.util.Normalizer;
import br.com.labor.validator.BrazilianDocuments;
import br.com.labor.validator.EmailDomainChecker;
import br.com.labor.validator.Phone;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * Same checks as the legacy ValidationController: format first, then uniqueness. Rate-limited per IP
 * because the endpoint is public and reveals whether a value is registered (FIX S16).
 */
@Service
public class FieldValidationServiceImpl implements FieldValidationService {

    private static final int MAX_CHECKS = 30;
    private static final Duration WINDOW = Duration.ofMinutes(1);
    private static final Pattern PHONE = Pattern.compile(Phone.REGEX);
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final AccountUniquenessService uniqueness;
    private final EmailDomainChecker emailDomains;
    private final RateLimiter rateLimiter;

    public FieldValidationServiceImpl(AccountUniquenessService uniqueness, EmailDomainChecker emailDomains,
                                      RateLimiter rateLimiter) {
        this.uniqueness = uniqueness;
        this.emailDomains = emailDomains;
        this.rateLimiter = rateLimiter;
    }

    @Override
    public FieldValidationResponse validate(FieldValidationRequest request, String clientIp) {
        if (request.value() == null || request.value().isBlank()) {
            return FieldValidationResponse.ok();
        }
        rateLimiter.consume("field-validation:" + clientIp, MAX_CHECKS, WINDOW, "Muitas verificações seguidas.");
        return formatError(request.field(), request.value())
                .or(() -> uniqueness.conflict(request.accountType(), uniqueField(request.field()),
                        normalize(request.field(), request.value()), null))
                .map(FieldValidationResponse::invalid)
                .orElseGet(FieldValidationResponse::ok);
    }

    private Optional<String> formatError(ValidatableField field, String value) {
        boolean valid = switch (field) {
            case EMAIL -> EMAIL.matcher(value.trim()).matches()
                    && emailDomains.acceptsMail(value.substring(value.indexOf('@') + 1).trim());
            case CPF -> BrazilianDocuments.isValidCpf(value);
            case CNPJ -> BrazilianDocuments.isValidCnpj(value);
            case PHONE -> PHONE.matcher(value).matches();
            case USERNAME -> true;
        };
        return valid ? Optional.empty() : Optional.of(formatMessage(field));
    }

    private static String formatMessage(ValidatableField field) {
        return switch (field) {
            case EMAIL -> "O formato do e-mail é inválido.";
            case CPF -> "O CPF informado é inválido.";
            case CNPJ -> "O CNPJ informado é inválido.";
            case PHONE -> "O telefone deve estar no formato (99) 99999-9999.";
            case USERNAME -> "";
        };
    }

    private static String normalize(ValidatableField field, String value) {
        return switch (field) {
            case EMAIL -> Normalizer.email(value);
            case USERNAME -> Normalizer.username(value);
            case CPF, CNPJ, PHONE -> Normalizer.digits(value);
        };
    }

    private static UniqueField uniqueField(ValidatableField field) {
        return UniqueField.valueOf(field.name());
    }
}
