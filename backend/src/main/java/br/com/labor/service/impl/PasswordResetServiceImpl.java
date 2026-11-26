package br.com.labor.service.impl;

import br.com.labor.config.MailProperties;
import br.com.labor.dtos.auth.ForgotPasswordRequest;
import br.com.labor.dtos.auth.ResetPasswordRequest;
import br.com.labor.exception.BusinessException;
import br.com.labor.models.Account;
import br.com.labor.models.AccountType;
import br.com.labor.models.PasswordResetToken;
import br.com.labor.repository.PasswordResetTokenRepository;
import br.com.labor.service.AccountLookupService;
import br.com.labor.service.MailService;
import br.com.labor.service.PasswordResetService;
import br.com.labor.service.RefreshTokenService;
import br.com.labor.util.Normalizer;
import br.com.labor.util.SecureTokens;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {

    static final String INVALID_TOKEN = "Esse código de redefinição de senha é inválido.";
    private static final Duration TOKEN_TTL = Duration.ofMinutes(60);
    private static final Duration THROTTLE = Duration.ofSeconds(60);

    private final AccountLookupService accounts;
    private final PasswordResetTokenRepository tokens;
    private final RefreshTokenService refreshTokens;
    private final MailService mail;
    private final PasswordEncoder passwordEncoder;
    private final MailProperties mailProperties;
    private final Clock clock;

    public PasswordResetServiceImpl(AccountLookupService accounts, PasswordResetTokenRepository tokens,
                                    RefreshTokenService refreshTokens, MailService mail,
                                    PasswordEncoder passwordEncoder, MailProperties mailProperties, Clock clock) {
        this.accounts = accounts;
        this.tokens = tokens;
        this.refreshTokens = refreshTokens;
        this.mail = mail;
        this.passwordEncoder = passwordEncoder;
        this.mailProperties = mailProperties;
        this.clock = clock;
    }

    @Override
    public void requestReset(ForgotPasswordRequest request) {
        accounts.findByEmail(request.accountType(), Normalizer.email(request.email()))
                .filter(account -> !recentlyRequested(account))
                .ifPresent(this::sendResetLink);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        Instant now = clock.instant();
        PasswordResetToken token = tokens.findByTokenHash(SecureTokens.sha256(request.token()))
                .filter(candidate -> candidate.isUsable(now))
                .orElseThrow(() -> BusinessException.field("token", INVALID_TOKEN));
        token.markUsed(now);

        Account account = accountOf(token);
        account.setPasswordHash(passwordEncoder.encode(request.password()));
        refreshTokens.revokeAll(account.asPrincipal());
    }

    @Scheduled(cron = "0 30 4 * * *")
    void purgeExpired() {
        tokens.deleteExpiredBefore(clock.instant().minus(Duration.ofDays(1)));
    }

    private boolean recentlyRequested(Account account) {
        return tokens.existsByAccountTypeAndAccountIdAndCreatedAtAfter(
                account.type(), account.getId(), clock.instant().minus(THROTTLE));
    }

    private void sendResetLink(Account account) {
        Instant now = clock.instant();
        tokens.invalidateAll(account.type(), account.getId(), now);
        String raw = SecureTokens.newToken();
        tokens.save(new PasswordResetToken(SecureTokens.sha256(raw), account.type(), account.getId(), now.plus(TOKEN_TTL)));
        mail.sendPasswordReset(account.getEmail(), account.getName(), resetLink(account.type(), raw));
    }

    private String resetLink(AccountType type, String rawToken) {
        String area = type == AccountType.WORKER ? "workers" : "enterprises";
        return mailProperties.frontUrl().replaceAll("/+$", "") + "/" + area.toLowerCase(Locale.ROOT)
                + "/reset-password?token=" + rawToken;
    }

    private Account accountOf(PasswordResetToken token) {
        return token.getAccountType() == AccountType.WORKER
                ? accounts.requireWorker(token.getAccountId())
                : accounts.requireCompany(token.getAccountId());
    }
}
