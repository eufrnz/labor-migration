package br.com.labor.service;

import br.com.labor.dtos.auth.AccountResponse;
import br.com.labor.dtos.auth.AuthResponse;
import br.com.labor.dtos.auth.CompanyRegisterRequest;
import br.com.labor.dtos.auth.LoginRequest;
import br.com.labor.dtos.auth.WebSocketTicketResponse;
import br.com.labor.dtos.auth.WorkerRegisterRequest;
import br.com.labor.models.AccountType;
import br.com.labor.security.AuthenticatedAccount;

/** Sign-up, login and session lifecycle for both account types. */
public interface AuthService {

    AuthResponse registerWorker(WorkerRegisterRequest request);

    AuthResponse registerCompany(CompanyRegisterRequest request);

    AuthResponse login(AccountType type, LoginRequest request, String clientIp);

    AuthResponse refresh(String refreshToken);

    void logout(String refreshToken);

    AccountResponse currentAccount(AuthenticatedAccount account);

    WebSocketTicketResponse webSocketTicket(AuthenticatedAccount account);
}
