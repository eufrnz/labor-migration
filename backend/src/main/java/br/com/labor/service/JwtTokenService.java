package br.com.labor.service;

import br.com.labor.security.AuthenticatedAccount;
import br.com.labor.models.AccountType;
import br.com.labor.config.JwtConfig;
import br.com.labor.config.JwtProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Issues and reads JWTs: API access tokens and WebSocket tickets. */
@Service
public class JwtTokenService {

    static final String ACCOUNT_TYPE_CLAIM = "type";
    static final String ACCOUNT_ID_CLAIM = "aid";

    private final JwtEncoder encoder;
    private final JwtProperties properties;
    private final Clock clock;

    public JwtTokenService(JwtEncoder encoder, JwtProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    public IssuedToken issueAccessToken(AuthenticatedAccount account) {
        return issue(account, JwtConfig.API_AUDIENCE, properties.accessTtl().toSeconds());
    }

    public IssuedToken issueWebSocketTicket(AuthenticatedAccount account) {
        return issue(account, JwtConfig.WEBSOCKET_AUDIENCE, properties.wsTicketTtl().toSeconds());
    }

    public static AuthenticatedAccount accountFrom(Jwt jwt) {
        return new AuthenticatedAccount(
                UUID.fromString(jwt.getClaimAsString(ACCOUNT_ID_CLAIM)),
                AccountType.valueOf(jwt.getClaimAsString(ACCOUNT_TYPE_CLAIM)));
    }

    private IssuedToken issue(AuthenticatedAccount account, String audience, long ttlSeconds) {
        Instant now = clock.instant();
        Instant expiresAt = now.plusSeconds(ttlSeconds);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.issuer())
                .subject(account.getName())
                .audience(List.of(audience))
                .issuedAt(now)
                .expiresAt(expiresAt)
                .claim(ACCOUNT_TYPE_CLAIM, account.type().name())
                .claim(ACCOUNT_ID_CLAIM, account.id().toString())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String value = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedToken(value, expiresAt, ttlSeconds);
    }

    public record IssuedToken(String value, Instant expiresAt, long expiresInSeconds) {
    }
}
