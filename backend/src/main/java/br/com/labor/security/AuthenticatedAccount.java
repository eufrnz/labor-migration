package br.com.labor.security;

import br.com.labor.models.AccountType;

import java.security.Principal;
import java.util.UUID;

/** Request principal: id and type of the logged account, read from the JWT. */
public record AuthenticatedAccount(UUID id, AccountType type) implements Principal {

    /** Also used as the STOMP user name ({@code WORKER:0190...}). */
    @Override
    public String getName() {
        return name(type, id);
    }

    public static String name(AccountType type, UUID id) {
        return type.name() + ":" + id;
    }

    public static AuthenticatedAccount worker(UUID id) {
        return new AuthenticatedAccount(id, AccountType.WORKER);
    }

    public static AuthenticatedAccount company(UUID id) {
        return new AuthenticatedAccount(id, AccountType.COMPANY);
    }
}
