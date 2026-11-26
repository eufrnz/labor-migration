package br.com.labor.controller;

import br.com.labor.dtos.auth.AccountResponse;
import br.com.labor.dtos.auth.AuthResponse;
import br.com.labor.dtos.auth.CompanyRegisterRequest;
import br.com.labor.dtos.auth.ForgotPasswordRequest;
import br.com.labor.dtos.auth.LoginRequest;
import br.com.labor.dtos.auth.RefreshTokenRequest;
import br.com.labor.dtos.auth.ResetPasswordRequest;
import br.com.labor.dtos.auth.WebSocketTicketResponse;
import br.com.labor.dtos.auth.WorkerRegisterRequest;
import br.com.labor.dtos.common.MessageResponse;
import br.com.labor.models.AccountType;
import br.com.labor.security.AuthenticatedAccount;
import br.com.labor.service.AuthService;
import br.com.labor.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Cadastro, login, sessão e recuperação de senha")
public class AuthController {

    private final AuthService authService;
    private final PasswordResetService passwordResetService;

    public AuthController(AuthService authService, PasswordResetService passwordResetService) {
        this.authService = authService;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/workers/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra um trabalhador e já inicia a sessão")
    @ApiResponse(responseCode = "201", description = "Conta criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos (ProblemDetail com 'errors' por campo)")
    @ApiResponse(responseCode = "409", description = "E-mail, usuário, CPF ou telefone já cadastrado")
    public AuthResponse registerWorker(@Valid @RequestBody WorkerRegisterRequest request) {
        return authService.registerWorker(request);
    }

    @PostMapping("/companies/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastra uma empresa e já inicia a sessão")
    @ApiResponse(responseCode = "201", description = "Conta criada")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "409", description = "E-mail, CNPJ ou telefone já cadastrado")
    public AuthResponse registerCompany(@Valid @RequestBody CompanyRegisterRequest request) {
        return authService.registerCompany(request);
    }

    @PostMapping("/workers/login")
    @Operation(summary = "Login de trabalhador")
    @ApiResponse(responseCode = "200", description = "Autenticado")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    @ApiResponse(responseCode = "429", description = "Muitas tentativas (5 por minuto)")
    public AuthResponse loginWorker(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return authService.login(AccountType.WORKER, request, http.getRemoteAddr());
    }

    @PostMapping("/companies/login")
    @Operation(summary = "Login de empresa")
    @ApiResponse(responseCode = "200", description = "Autenticado")
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas")
    @ApiResponse(responseCode = "429", description = "Muitas tentativas (5 por minuto)")
    public AuthResponse loginCompany(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        return authService.login(AccountType.COMPANY, request, http.getRemoteAddr());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Troca o refresh token por um novo par de tokens (rotação)")
    @ApiResponse(responseCode = "200", description = "Novos tokens")
    @ApiResponse(responseCode = "401", description = "Refresh token inválido, expirado ou reutilizado")
    public AuthResponse refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Revoga o refresh token")
    public void logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.refreshToken());
    }

    @GetMapping("/me")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Conta autenticada")
    @ApiResponse(responseCode = "401", description = "Não autenticado")
    public AccountResponse me(@AuthenticationPrincipal AuthenticatedAccount account) {
        return authService.currentAccount(account);
    }

    @PostMapping("/ws-ticket")
    @SecurityRequirement(name = "bearer")
    @Operation(summary = "Ticket de 60 s para conectar no WebSocket do chat")
    public WebSocketTicketResponse webSocketTicket(@AuthenticationPrincipal AuthenticatedAccount account) {
        return authService.webSocketTicket(account);
    }

    @PostMapping("/password/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Envia o link de redefinição de senha",
            description = "Sempre responde 202, exista ou não a conta, para não revelar e-mails cadastrados.")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request);
        return new MessageResponse("Se o e-mail estiver cadastrado, enviaremos um link para redefinir a sua senha.");
    }

    @PostMapping("/password/reset")
    @Operation(summary = "Define a nova senha a partir do token recebido por e-mail")
    @ApiResponse(responseCode = "200", description = "Senha redefinida; todas as sessões são encerradas")
    @ApiResponse(responseCode = "400", description = "Token inválido/expirado ou senha inválida")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.ok(new MessageResponse("Sua senha foi redefinida!"));
    }
}
