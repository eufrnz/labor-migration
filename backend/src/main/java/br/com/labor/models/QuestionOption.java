package br.com.labor.models;

import br.com.labor.models.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "question_options")
public class QuestionOption extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "text", nullable = false)
    private String text;

    @Column(name = "points", nullable = false)
    private short points;

    @Column(name = "position", nullable = false)
    private short position;

    protected QuestionOption() {
    }

    public QuestionOption(Question question, String text, short points, short position) {
        this.question = question;
        this.text = text;
        this.points = points;
        this.position = position;
    }

    public boolean belongsTo(Question candidate) {
        return question.equals(candidate);
    }

    public Question getQuestion() {
        return question;
    }

    public String getText() {
        return text;
    }

    public short getPoints() {
        return points;
    }

    public short getPosition() {
        return position;
    }
}
