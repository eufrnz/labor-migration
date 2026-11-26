package br.com.labor.support;

import br.com.labor.security.AuthenticatedAccount;
import br.com.labor.service.JwtTokenService;
import java.util.UUID;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** Issues real signed access tokens so tests exercise the actual JWT filter. */
public class TestTokens {

    private final JwtTokenService jwtTokenService;

    public TestTokens(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    public RequestPostProcessor as(AuthenticatedAccount account) {
        String token = jwtTokenService.issueAccessToken(account).value();
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    public RequestPostProcessor asWorker(UUID id) {
        return as(AuthenticatedAccount.worker(id));
    }

    public RequestPostProcessor asCompany(UUID id) {
        return as(AuthenticatedAccount.company(id));
    }

    public RequestPostProcessor anyWorker() {
        return asWorker(UUID.randomUUID());
    }

    public RequestPostProcessor anyCompany() {
        return asCompany(UUID.randomUUID());
    }
}
