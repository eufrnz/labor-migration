package br.com.labor.exception;

import java.net.URI;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/** Factory for RFC 7807 responses used by the MVC advice and the security handlers. */
public final class Problems {

    public static final String VALIDATION_TITLE = "Os dados enviados são inválidos.";
    private static final String TYPE_BASE = "https://labor.app/problems/";

    private Problems() {
    }

    public static ProblemDetail of(HttpStatus status, String type, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(TYPE_BASE + type));
        problem.setTitle(title);
        return problem;
    }

    public static ProblemDetail validation(Map<String, String> errors) {
        String detail = errors.isEmpty() ? VALIDATION_TITLE : errors.values().iterator().next();
        ProblemDetail problem = of(HttpStatus.BAD_REQUEST, "validation", VALIDATION_TITLE, detail);
        problem.setProperty("errors", errors);
        return problem;
    }

    public static ProblemDetail unauthorized() {
        return of(HttpStatus.UNAUTHORIZED, "unauthenticated", "Não autenticado", "Faça login para continuar.");
    }

    public static ProblemDetail forbidden() {
        return of(HttpStatus.FORBIDDEN, "forbidden", "Acesso negado", "Você não tem permissão para realizar esta ação.");
    }
}
