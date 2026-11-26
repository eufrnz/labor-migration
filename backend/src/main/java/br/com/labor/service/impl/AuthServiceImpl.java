package br.com.labor.service.impl;

import br.com.labor.dtos.auth.AccountResponse;
import br.com.labor.dtos.auth.AuthResponse;
import br.com.labor.dtos.auth.CompanyRegisterRequest;
import br.com.labor.dtos.auth.LoginRequest;
import br.com.labor.dtos.auth.WebSocketTicketResponse;
import br.com.labor.dtos.auth.WorkerRegisterRequest;
import br.com.labor.exception.BusinessException;
import br.com.labor.mapper.AccountMapper;
import br.com.labor.models.Account;
import br.com.labor.models.AccountType;
import br.com.labor.models.Company;
import br.com.labor.models.Worker;
import br.com.labor.security.AuthenticatedAccount;
import br.com.labor.service.AccountLookupService;
import br.com.labor.service.AccountUniquenessService;
import br.com.labor.service.AccountUniquenessService.UniqueField;
import br.com.labor.service.AuthService;
import br.com.labor.service.JwtTokenService;
import br.com.labor.service.RateLimiter;
import br.com.labor.service.RefreshTokenService;
import br.com.labor.util.Normalizer;
import java.time.Duration;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {

    static final String INVALID_CREDENTIALS = "Credenciais informadas não correspondem com nossos registros.";
    private static final String TOO_MANY_ATTEMPTS = "Você realizou muitas tentativas de login.";
    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(1);

    private final AccountLookupService accounts;
    private final AccountUniquenessService uniqueness;
    private final RefreshTokenService refreshTokens;
    private final JwtTokenService jwtTokens;
    private final RateLimiter rateLimiter;
    private final PasswordEncoder passwordEncoder;
    private final AccountMapper accountMapper;
    private final String dummyHash;

    public AuthServiceImpl(AccountLookupService accounts, AccountUniquenessService uniqueness,
                           RefreshTokenService refreshTokens, JwtTokenService jwtTokens, RateLimiter rateLimiter,
                           PasswordEncoder passwordEncoder, AccountMapper accountMapper) {
        this.accounts = accounts;
        this.uniqueness = uniqueness;
        this.refreshTokens = refreshTokens;
        this.jwtTokens = jwtTokens;
        this.rateLimiter = rateLimiter;
        this.passwordEncoder = passwordEncoder;
        this.accountMapper = accountMapper;
        this.dummyHash = passwordEncoder.encode("timing-attack-protection");
    }

    @Override
    public AuthResponse registerWorker(WorkerRegisterRequest request) {
        Worker worker = new Worker();
        worker.setName(request.name().trim());
        worker.setUsername(Normalizer.username(request.username()));
        worker.setEmail(Normalizer.email(request.email()));
        worker.setCpf(Normalizer.digits(request.cpf()));
        worker.setPhone(Normalizer.digits(request.phone()));
        worker.setBirthDate(request.birthDate());

        assertAvailable(AccountType.WORKER, Map.of(
                UniqueField.USERNAME, worker.getUsername(),
                UniqueField.EMAIL, worker.getEmail(),
                UniqueField.CPF, worker.getCpf(),
                UniqueField.PHONE, worker.getPhone()));

        return createAccount(worker, request.password());
    }

    @Override
    public AuthResponse registerCompany(CompanyRegisterRequest request) {
        Company company = new Company();
        company.setName(request.name().trim());
        company.setIndustry(request.industry().trim());
        company.setEmail(Normalizer.email(request.email()));
        company.setCnpj(Normalizer.digits(request.cnpj()));
        company.setPhone(Normalizer.digits(request.phone()));

        assertAvailable(AccountType.COMPANY, Map.of(
                UniqueField.EMAIL, company.getEmail(),
                UniqueField.CNPJ, company.getCnpj(),
                UniqueField.PHONE, company.getPhone()));

        return createAccount(company, request.password());
    }

    @Override
    public AuthResponse login(AccountType type, LoginRequest request, String clientIp) {
        String email = Normalizer.email(request.email());
        String throttleKey = "login:" + type + ":" + email + "|" + clientIp;
        rateLimiter.check(throttleKey, MAX_LOGIN_ATTEMPTS, LOGIN_WINDOW, TOO_MANY_ATTEMPTS);

        Account account = accounts.findByEmail(type, email).orElse(null);
        String hash = account == null ? dummyHash : account.getPasswordHash();
        if (!passwordEncoder.matches(request.password(), hash) || account == null) {
            rateLimiter.hit(throttleKey, LOGIN_WINDOW);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, INVALID_CREDENTIALS, Map.of("email", INVALID_CREDENTIALS));
        }
        rateLimiter.reset(throttleKey);
        return issueTokens(account, request.rememberMe());
    }

    @Override
    public AuthResponse refresh(String refreshToken) {
        RefreshTokenService.Rotation rotation = refreshTokens.rotate(refreshToken);
        Account account = accounts.require(rotation.account());
        return response(account, rotation.token());
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokens.revoke(refreshToken);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse currentAccount(AuthenticatedAccount account) {
        return accountMapper.toResponse(accounts.require(account));
    }

    @Override
    @Transactional(readOnly = true)
    public WebSocketTicketResponse webSocketTicket(AuthenticatedAccount account) {
        JwtTokenService.IssuedToken ticket = jwtTokens.issueWebSocketTicket(account);
        return new WebSocketTicketResponse(ticket.value(), ticket.expiresInSeconds());
    }

    private void assertAvailable(AccountType type, Map<UniqueField, String> values) {
        values.forEach((field, value) -> uniqueness.assertAvailable(type, field, value, null));
    }

    private AuthResponse createAccount(Account account, String rawPassword) {
        account.setPasswordHash(passwordEncoder.encode(rawPassword));
        Account saved = accounts.save(account);
        return issueTokens(saved, false);
    }

    private AuthResponse issueTokens(Account account, boolean rememberMe) {
        return response(account, refreshTokens.issue(account.asPrincipal(), rememberMe));
    }

    private AuthResponse response(Account account, RefreshTokenService.IssuedRefreshToken refreshToken) {
        JwtTokenService.IssuedToken access = jwtTokens.issueAccessToken(account.asPrincipal());
        return new AuthResponse(access.value(), access.expiresInSeconds(), refreshToken.value(),
                refreshToken.expiresAt(), refreshToken.rememberMe(), accountMapper.toResponse(account));
    }
}
