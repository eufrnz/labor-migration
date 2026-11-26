package br.com.labor.service;

/** Outgoing e-mail (sent asynchronously). */
public interface MailService {

    void sendPasswordReset(String to, String name, String resetLink);
}
