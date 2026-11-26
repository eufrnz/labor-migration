package br.com.labor.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.labor.dtos.auth.AccountResponse;
import br.com.labor.dtos.auth.AuthResponse;
import br.com.labor.exception.BusinessException;
import br.com.labor.models.AccountType;
import br.com.labor.service.AuthService;
import br.com.labor.service.FieldValidationService;
import br.com.labor.service.FileStorageService;
import br.com.labor.service.PasswordResetService;
import br.com.labor.support.ControllerTest;
import br.com.labor.support.TestTokens;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@ControllerTest
class AuthControllerTest {

    private static final String VALID_WORKER = """
            {"name":"Maria Silva","username":"@maria","email":"maria@gmail.com","cpf":"529.982.247-25",
             "phone":"(11) 98765-4321","birthDate":"15/03/1998","password":"segredo123","passwordConfirmation":"segredo123"}""";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private TestTokens tokens;
    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private PasswordResetService passwordResetService;
    @MockitoBean
    private FieldValidationService fieldValidationService;
    @MockitoBean
    private FileStorageService fileStorageService;

    @Test
    void registersWorker() throws Exception {
        given(authService.registerWorker(any())).willReturn(authResponse(AccountType.WORKER));

        mvc.perform(post("/api/auth/workers/register").contentType(MediaType.APPLICATION_JSON).content(VALID_WORKER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("access"))
                .andExpect(jsonPath("$.account.type").value("WORKER"));
    }

    @Test
    void rejectsInvalidSignUpWithProblemDetail() throws Exception {
        String invalid = """
                {"name":"","username":"@maria","email":"not-an-email","cpf":"111.111.111-11",
                 "phone":"11987654321","birthDate":"15/03/2999","password":"123","passwordConfirmation":"456"}""";

        mvc.perform(post("/api/auth/workers/register").contentType(MediaType.APPLICATION_JSON).content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.name").value("O campo nome completo é obrigatório."))
                .andExpect(jsonPath("$.errors.cpf").value("O CPF informado é inválido."))
                .andExpect(jsonPath("$.errors.phone").value("O telefone deve estar no formato (99) 99999-9999."))
                .andExpect(jsonPath("$.errors.birthDate").value("A data de nascimento deve ser uma data passada."))
                .andExpect(jsonPath("$.errors.passwordConfirmation").exists());
    }

    @Test
    void rejectsMalformedDate() throws Exception {
        String body = VALID_WORKER.replace("15/03/1998", "1998-03-15");

        mvc.perform(post("/api/auth/workers/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.birthDate").exists());
    }

    @Test
    void loginFailureReturns401WithFieldMessage() throws Exception {
        String message = "Credenciais informadas não correspondem com nossos registros.";
        given(authService.login(eq(AccountType.COMPANY), any(), anyString()))
                .willThrow(new BusinessException(HttpStatus.UNAUTHORIZED, message, Map.of("email", message)));

        mvc.perform(post("/api/auth/companies/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"a@b.com\",\"password\":\"x\",\"rememberMe\":false}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.errors.email").value(message));
    }

    @Test
    void meRequiresAuthentication() throws Exception {
        mvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Não autenticado"));
    }

    @Test
    void meRejectsTamperedToken() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void meReturnsAccountForValidToken() throws Exception {
        UUID id = UUID.randomUUID();
        given(authService.currentAccount(any())).willReturn(
                new AccountResponse(id, AccountType.COMPANY, "Bar do Zé", "a@b.com", null, false));

        mvc.perform(get("/api/auth/me").with(tokens.asCompany(id)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.type").value("COMPANY"));
    }

    @Test
    void forgotPasswordAlwaysAccepted() throws Exception {
        mvc.perform(post("/api/auth/password/forgot").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ninguem@labor.app\",\"accountType\":\"WORKER\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.message").exists());
    }

    private static AuthResponse authResponse(AccountType type) {
        return new AuthResponse("access", 900, "refresh", Instant.now().plusSeconds(3600), false,
                new AccountResponse(UUID.randomUUID(), type, "Maria", "maria@gmail.com", null, false));
    }
}
