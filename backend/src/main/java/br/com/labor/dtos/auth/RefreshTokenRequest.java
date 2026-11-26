package br.com.labor.dtos.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshTokenRequest(@NotBlank(message = "O campo refreshToken é obrigatório.") String refreshToken) {
}
