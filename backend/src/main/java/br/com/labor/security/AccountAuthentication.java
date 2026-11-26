package br.com.labor.security;

import java.util.List;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/** Authentication whose principal is an {@link AuthenticatedAccount} (injectable with @AuthenticationPrincipal). */
public class AccountAuthentication extends AbstractAuthenticationToken {

    private final AuthenticatedAccount account;
    private final transient Jwt jwt;

    public AccountAuthentication(AuthenticatedAccount account, Jwt jwt) {
        super(List.of(new SimpleGrantedAuthority(account.type().role())));
        this.account = account;
        this.jwt = jwt;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return jwt;
    }

    @Override
    public AuthenticatedAccount getPrincipal() {
        return account;
    }

    @Override
    public String getName() {
        return account.getName();
    }
}
