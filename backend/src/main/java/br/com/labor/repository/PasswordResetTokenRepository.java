package br.com.labor.repository;

import br.com.labor.models.AccountType;
import br.com.labor.models.PasswordResetToken;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    boolean existsByAccountTypeAndAccountIdAndCreatedAtAfter(AccountType type, UUID accountId, Instant after);

    @Modifying
    @Query("update PasswordResetToken t set t.usedAt = :now "
            + "where t.accountType = :type and t.accountId = :accountId and t.usedAt is null")
    int invalidateAll(@Param("type") AccountType type, @Param("accountId") UUID accountId, @Param("now") Instant now);

    @Modifying
    @Query("delete from PasswordResetToken t where t.expiresAt < :threshold")
    int deleteExpiredBefore(@Param("threshold") Instant threshold);
}
