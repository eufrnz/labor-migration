package br.com.labor.service.impl;

import br.com.labor.config.MailProperties;
import br.com.labor.service.MailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SmtpMailService implements MailService {

    private static final Logger log = LoggerFactory.getLogger(SmtpMailService.class);

    private final JavaMailSender sender;
    private final MailProperties properties;

    public SmtpMailService(JavaMailSender sender, MailProperties properties) {
        this.sender = sender;
        this.properties = properties;
    }

    @Async
    @Override
    public void sendPasswordReset(String to, String name, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(properties.from());
        message.setTo(to);
        message.setSubject("Labor - Redefinição de senha");
        message.setText("""
                Olá, %s!

                Recebemos um pedido para redefinir a senha da sua conta no Labor.
                Para criar uma nova senha, acesse o link abaixo (válido por 60 minutos):

                %s

                Se você não fez este pedido, ignore este e-mail.
                """.formatted(name, resetLink));
        try {
            sender.send(message);
        } catch (MailException e) {
            log.error("Could not send password reset e-mail: {}", e.getClass().getSimpleName());
        }
    }
}
