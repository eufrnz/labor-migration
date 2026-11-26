package br.com.labor.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

/** Snapshot of the amount paid when a shift is confirmed (legacy {@code GastosEmpresas}). */
@Entity
@Table(name = "company_expenses")
public class CompanyExpense extends AuditableEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", nullable = false)
    private Shift shift;

    @Column(name = "amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "confirmed_at", nullable = false)
    private Instant confirmedAt;

    protected CompanyExpense() {
    }

    public CompanyExpense(Shift shift, Instant confirmedAt) {
        this.shift = shift;
        this.amount = shift.getJob().getPayAmount();
        this.confirmedAt = confirmedAt;
    }

    public Shift getShift() {
        return shift;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }
}
