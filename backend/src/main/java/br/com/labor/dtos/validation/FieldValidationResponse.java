package br.com.labor.dtos.validation;

public record FieldValidationResponse(boolean valid, String message) {

    public static FieldValidationResponse ok() {
        return new FieldValidationResponse(true, null);
    }

    public static FieldValidationResponse invalid(String message) {
        return new FieldValidationResponse(false, message);
    }
}
