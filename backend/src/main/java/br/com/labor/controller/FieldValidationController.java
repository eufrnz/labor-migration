package br.com.labor.controller;

import br.com.labor.dtos.validation.FieldValidationRequest;
import br.com.labor.dtos.validation.FieldValidationResponse;
import br.com.labor.service.FieldValidationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/validation")
@Tag(name = "Validação", description = "Validação em tempo real dos campos do cadastro")
public class FieldValidationController {

    private final FieldValidationService fieldValidationService;

    public FieldValidationController(FieldValidationService fieldValidationService) {
        this.fieldValidationService = fieldValidationService;
    }

    @PostMapping("/field")
    @Operation(summary = "Valida formato e disponibilidade de e-mail, usuário, CPF, CNPJ ou telefone",
            description = "Responde 200 com valid=false e a mensagem quando o valor é inválido ou já está em uso.")
    @ApiResponse(responseCode = "200", description = "Resultado da validação")
    @ApiResponse(responseCode = "429", description = "Limite de 30 verificações por minuto por IP")
    public FieldValidationResponse validate(@Valid @RequestBody FieldValidationRequest request, HttpServletRequest http) {
        return fieldValidationService.validate(request, http.getRemoteAddr());
    }
}
