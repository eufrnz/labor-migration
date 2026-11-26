package br.com.labor.service.impl;

import br.com.labor.exception.ResourceNotFoundException;
import br.com.labor.models.Account;
import br.com.labor.models.AccountType;
import br.com.labor.models.Company;
import br.com.labor.models.Worker;
import br.com.labor.repository.CompanyRepository;
import br.com.labor.repository.WorkerRepository;
import br.com.labor.security.AuthenticatedAccount;
import br.com.labor.service.AccountLookupService;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AccountLookupServiceImpl implements AccountLookupService {

    private final WorkerRepository workers;
    private final CompanyRepository companies;

    public AccountLookupServiceImpl(WorkerRepository workers, CompanyRepository companies) {
        this.workers = workers;
        this.companies = companies;
    }

    @Override
    public Account require(AuthenticatedAccount account) {
        return account.type() == AccountType.WORKER ? requireWorker(account.id()) : requireCompany(account.id());
    }

    @Override
    public Optional<Account> findByEmail(AccountType type, String normalizedEmail) {
        return type == AccountType.WORKER
                ? workers.findByEmail(normalizedEmail).map(Account.class::cast)
                : companies.findByEmail(normalizedEmail).map(Account.class::cast);
    }

    @Override
    public Worker requireWorker(UUID workerId) {
        return workers.findById(workerId).orElseThrow(() -> new ResourceNotFoundException("Trabalhador não encontrado."));
    }

    @Override
    public Company requireCompany(UUID companyId) {
        return companies.findById(companyId).orElseThrow(() -> new ResourceNotFoundException("Empresa não encontrada."));
    }

    @Override
    @Transactional
    public Account save(Account account) {
        return account instanceof Worker worker ? workers.save(worker) : companies.save((Company) account);
    }
}
