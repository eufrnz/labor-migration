package br.com.labor.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Chat message of the (worker, company) conversation. Replaces the polymorphic
 * remetente/destinatario columns of the legacy {@code mensagem_tb} with real foreign keys.
 */
@Entity
@Table(name = "messages")
public class Message extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender", length = 10, nullable = false)
    private AccountType sender;

    @Column(name = "body", length = 1000)
    private String body;

    @Column(name = "attachment_path")
    private String attachmentPath;

    @Column(name = "read_at")
    private Instant readAt;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    protected Message() {
    }

    public Message(Worker worker, Company company, AccountType sender, String body, String attachmentPath, Instant sentAt) {
        this.worker = worker;
        this.company = company;
        this.sender = sender;
        this.body = body;
        this.attachmentPath = attachmentPath;
        this.sentAt = sentAt;
    }

    public Worker getWorker() {
        return worker;
    }

    public Company getCompany() {
        return company;
    }

    public AccountType getSender() {
        return sender;
    }

    public String getBody() {
        return body;
    }

    public String getAttachmentPath() {
        return attachmentPath;
    }

    public Instant getReadAt() {
        return readAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }
}
