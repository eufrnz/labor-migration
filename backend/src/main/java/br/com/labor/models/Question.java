package br.com.labor.models;

import br.com.labor.models.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
public class Question extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(name = "text", nullable = false)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", length = 20, nullable = false)
    private QuestionCategory category;

    @Column(name = "position", nullable = false)
    private short position;

    @OneToMany(mappedBy = "question")
    @OrderBy("position ASC")
    private List<QuestionOption> options = new ArrayList<>();

    protected Question() {
    }

    public Question(Skill skill, String text, QuestionCategory category, short position) {
        this.skill = skill;
        this.text = text;
        this.category = category;
        this.position = position;
    }

    public Skill getSkill() {
        return skill;
    }

    public String getText() {
        return text;
    }

    public QuestionCategory getCategory() {
        return category;
    }

    public short getPosition() {
        return position;
    }

    public List<QuestionOption> getOptions() {
        return List.copyOf(options);
    }
}
