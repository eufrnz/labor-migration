package br.com.labor.service.impl;

import br.com.labor.exception.BusinessException;
import br.com.labor.models.AccountType;
import br.com.labor.repository.CompanyRepository;
import br.com.labor.repository.WorkerRepository;
import br.com.labor.service.AccountUniquenessService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountUniquenessServiceImpl implements AccountUniquenessService {

    private final WorkerRepository workers;
    private final CompanyRepository companies;

    public AccountUniquenessServiceImpl(WorkerRepository workers, CompanyRepository companies) {
        this.workers = workers;
        this.companies = companies;
    }

    @Override
    public Optional<String> conflict(AccountType type, UniqueField field, String value, UUID excludingAccountId) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        boolean taken = type == AccountType.WORKER
                ? workerHas(field, value, excludingAccountId)
                : companyHas(field, value, excludingAccountId);
        return taken ? Optional.of(field.takenMessage()) : Optional.empty();
    }

    @Override
    public void assertAvailable(AccountType type, UniqueField field, String value, UUID excludingAccountId) {
        conflict(type, field, value, excludingAccountId)
                .ifPresent(message -> {
                    throw BusinessException.conflict(field.requestField(), message);
                });
    }

    private boolean workerHas(UniqueField field, String value, UUID excludingId) {
        return switch (field) {
            case EMAIL -> excludingId == null ? workers.existsByEmail(value) : workers.existsByEmailAndIdNot(value, excludingId);
            case USERNAME -> excludingId == null ? workers.existsByUsername(value) : workers.existsByUsernameAndIdNot(value, excludingId);
            case CPF -> excludingId == null ? workers.existsByCpf(value) : workers.existsByCpfAndIdNot(value, excludingId);
            case PHONE -> excludingId == null ? workers.existsByPhone(value) : workers.existsByPhoneAndIdNot(value, excludingId);
            case CNPJ -> false;
        };
    }

    private boolean companyHas(UniqueField field, String value, UUID excludingId) {
        return switch (field) {
            case EMAIL -> excludingId == null ? companies.existsByEmail(value) : companies.existsByEmailAndIdNot(value, excludingId);
            case CNPJ -> excludingId == null ? companies.existsByCnpj(value) : companies.existsByCnpjAndIdNot(value, excludingId);
            case PHONE -> excludingId == null ? companies.existsByPhone(value) : companies.existsByPhoneAndIdNot(value, excludingId);
            case USERNAME, CPF -> false;
        };
    }
}
