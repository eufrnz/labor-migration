package br.com.labor.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** A worker scheduled for a job (legacy {@code Escala}). Date, time and pay come from the job. */
@Entity
@Table(name = "shifts")
public class Shift extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10, nullable = false)
    private ShiftStatus status = ShiftStatus.PENDING;

    protected Shift() {
    }

    public Shift(Job job, Worker worker) {
        this.job = job;
        this.worker = worker;
    }

    public boolean isConfirmed() {
        return status == ShiftStatus.CONFIRMED;
    }

    public void confirm() {
        this.status = ShiftStatus.CONFIRMED;
    }

    public void revertToPending() {
        this.status = ShiftStatus.PENDING;
    }

    public Job getJob() {
        return job;
    }

    public Worker getWorker() {
        return worker;
    }

    public ShiftStatus getStatus() {
        return status;
    }
}
