package br.com.labor.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Rating of one side of a shift by the other: a company reviewing the worker (legacy
 * {@code avaliacoes_tb}) or a worker reviewing the company (new). The reviewee is derived from the shift.
 */
@Entity
@Table(name = "reviews")
public class Review extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shift_id", nullable = false)
    private Shift shift;

    @Enumerated(EnumType.STRING)
    @Column(name = "author_type", length = 10, nullable = false)
    private AccountType authorType;

    @Column(name = "rating", nullable = false, columnDefinition = "integer")
    private int rating;

    @Column(name = "comment", length = 1000)
    private String comment;

    protected Review() {
    }

    public Review(Shift shift, AccountType authorType, int rating, String comment) {
        this.shift = shift;
        this.authorType = authorType;
        this.rating = rating;
        this.comment = comment;
    }

    public Shift getShift() {
        return shift;
    }

    public AccountType getAuthorType() {
        return authorType;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }
}
