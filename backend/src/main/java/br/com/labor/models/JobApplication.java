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

/** A worker applying to a job by "liking" it, plus the company decision. */
@Entity
@Table(name = "job_applications")
public class JobApplication extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10, nullable = false)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    /** 0–100 match score (legacy {@code nota_ia}). */
    @Column(name = "match_score", nullable = false, columnDefinition = "tinyint")
    private int matchScore;

    @Column(name = "decided_at")
    private Instant decidedAt;

    protected JobApplication() {
    }

    public JobApplication(Job job, Worker worker, int matchScore) {
        this.job = job;
        this.worker = worker;
        this.matchScore = matchScore;
    }

    public void approve(Instant when) {
        decide(ApplicationStatus.APPROVED, when);
    }

    public void reject(Instant when) {
        decide(ApplicationStatus.REJECTED, when);
    }

    public boolean isPending() {
        return status == ApplicationStatus.PENDING;
    }

    public boolean isApproved() {
        return status == ApplicationStatus.APPROVED;
    }

    public void updateMatchScore(int score) {
        this.matchScore = score;
    }

    private void decide(ApplicationStatus decision, Instant when) {
        this.status = decision;
        this.decidedAt = when;
    }

    public Job getJob() {
        return job;
    }

    public Worker getWorker() {
        return worker;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }
}
