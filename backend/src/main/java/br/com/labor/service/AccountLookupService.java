package br.com.labor.service;

import br.com.labor.models.Account;
import br.com.labor.models.AccountType;
import br.com.labor.models.Company;
import br.com.labor.models.Worker;
import br.com.labor.security.AuthenticatedAccount;
import java.util.Optional;
import java.util.UUID;

/** Loads workers and companies behind a single abstraction (the legacy app had two guards). */
public interface AccountLookupService {

    Account require(AuthenticatedAccount account);

    Optional<Account> findByEmail(AccountType type, String normalizedEmail);

    Worker requireWorker(UUID workerId);

    Company requireCompany(UUID companyId);

    Account save(Account account);
}
