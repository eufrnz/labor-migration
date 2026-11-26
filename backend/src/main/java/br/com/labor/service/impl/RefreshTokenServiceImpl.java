package br.com.labor.service.impl;

import br.com.labor.config.JwtProperties;
import br.com.labor.exception.BusinessException;
import br.com.labor.models.RefreshToken;
import br.com.labor.repository.RefreshTokenRepository;
import br.com.labor.security.AuthenticatedAccount;
import br.com.labor.service.RefreshTokenService;
import br.com.labor.util.SecureTokens;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenServiceImpl.class);
    private static final String INVALID_SESSION = "Sua sessão expirou. Faça login novamente.";

    private final RefreshTokenRepository tokens;
    private final JwtProperties properties;
    private final Clock clock;

    public RefreshTokenServiceImpl(RefreshTokenRepository tokens, JwtProperties properties, Clock clock) {
        this.tokens = tokens;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public IssuedRefreshToken issue(AuthenticatedAccount account, boolean rememberMe) {
        String raw = SecureTokens.newToken();
        Duration ttl = rememberMe ? properties.rememberMeRefreshTtl() : properties.refreshTtl();
        Instant expiresAt = clock.instant().plus(ttl);
        tokens.save(new RefreshToken(SecureTokens.sha256(raw), account.type(), account.id(), rememberMe, expiresAt));
        return new IssuedRefreshToken(raw, expiresAt, rememberMe);
    }

    /** Keeps the "revoke everything" side effect even though the call ends with an exception. */
    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public Rotation rotate(String rawToken) {
        Instant now = clock.instant();
        RefreshToken current = tokens.findByTokenHash(SecureTokens.sha256(rawToken))
                .orElseThrow(RefreshTokenServiceImpl::invalidSession);
        AuthenticatedAccount account = new AuthenticatedAccount(current.getAccountId(), current.getAccountType());
        if (current.isRevoked()) {
            log.warn("Revoked refresh token reused; revoking all sessions of {}", account.getName());
            tokens.revokeAll(account.type(), account.id(), now);
            throw invalidSession();
        }
        if (!current.isActive(now)) {
            throw invalidSession();
        }
        current.revoke(now);
        return new Rotation(account, issue(account, current.isRememberMe()));
    }

    @Override
    public void revoke(String rawToken) {
        tokens.findByTokenHash(SecureTokens.sha256(rawToken)).ifPresent(token -> token.revoke(clock.instant()));
    }

    @Override
    public void revokeAll(AuthenticatedAccount account) {
        tokens.revokeAll(account.type(), account.id(), clock.instant());
    }

    @Scheduled(cron = "0 0 4 * * *")
    void purgeExpired() {
        int removed = tokens.deleteExpiredBefore(clock.instant().minus(Duration.ofDays(1)));
        log.info("Purged {} expired refresh tokens", removed);
    }

    private static BusinessException invalidSession() {
        return new BusinessException(HttpStatus.UNAUTHORIZED, INVALID_SESSION);
    }
}
