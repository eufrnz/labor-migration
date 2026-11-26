package br.com.labor.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/** Job posting (legacy {@code Vaga}). The legacy free-text "HH:mm - HH:mm" became start/end times. */
@Entity
@Table(name = "jobs")
public class Job extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    /** Legacy {@code funcVaga} (a skill id stored as text). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    /** Legacy {@code tipoVaga}. */
    @Column(name = "title", length = 100, nullable = false)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "text")
    private String description;

    @Column(name = "pay_amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal payAmount;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "image_path")
    private String imagePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 10, nullable = false)
    private JobStatus status = JobStatus.OPEN;

    protected Job() {
    }

    public Job(Company company, Skill skill, JobDetails details) {
        this.company = company;
        this.skill = skill;
        this.title = details.title();
        this.description = details.description();
        this.payAmount = details.payAmount();
        this.workDate = details.workDate();
        this.startTime = details.startTime();
        this.endTime = details.endTime();
    }

    public boolean isOwnedBy(UUID companyId) {
        return company.getId().equals(companyId);
    }

    public boolean isOpen() {
        return status == JobStatus.OPEN;
    }

    public void close() {
        this.status = JobStatus.CLOSED;
    }

    public Company getCompany() {
        return company;
    }

    public Skill getSkill() {
        return skill;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public LocalDate getWorkDate() {
        return workDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public JobStatus getStatus() {
        return status;
    }

    /** Values needed to create a job. */
    public record JobDetails(String title, String description, BigDecimal payAmount,
                             LocalDate workDate, LocalTime startTime, LocalTime endTime) {
    }
}
