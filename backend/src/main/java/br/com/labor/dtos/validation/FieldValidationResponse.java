package br.com.labor.dtos.validation;

import io.swagger.v3.oas.annotations.media.Schema;

public record FieldValidationResponse(boolean valid, @Schema(nullable = true) String message) {

    public static FieldValidationResponse ok() {
        return new FieldValidationResponse(true, null);
    }

    public static FieldValidationResponse invalid(String message) {
        return new FieldValidationResponse(false, message);
    }
}
