package br.com.labor.models;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Opaque refresh token. Only its SHA-256 hash is persisted. */
@Entity
@Table(name = "refresh_tokens")
public class RefreshToken extends CreatedOnlyEntity {

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "token_hash", length = 64, nullable = false, columnDefinition = "char(64)")
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", length = 10, nullable = false)
    private AccountType accountType;

    @Column(name = "account_id", nullable = false, columnDefinition = "uuid")
    private UUID accountId;

    @Column(name = "remember_me", nullable = false)
    private boolean rememberMe;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    protected RefreshToken() {
    }

    public RefreshToken(String tokenHash, AccountType accountType, UUID accountId, boolean rememberMe, Instant expiresAt) {
        this.tokenHash = tokenHash;
        this.accountType = accountType;
        this.accountId = accountId;
        this.rememberMe = rememberMe;
        this.expiresAt = expiresAt;
    }

    public boolean isActive(Instant now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public void revoke(Instant now) {
        this.revokedAt = now;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public UUID getAccountId() {
        return accountId;
    }

    public boolean isRememberMe() {
        return rememberMe;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }
}
