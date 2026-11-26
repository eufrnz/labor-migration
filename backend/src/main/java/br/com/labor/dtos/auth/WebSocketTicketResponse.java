package br.com.labor.dtos.auth;

/** Short-lived (60 s) token used to authenticate the STOMP CONNECT frame. */
public record WebSocketTicketResponse(String ticket, long expiresIn) {
}
