package br.com.labor.models;

import br.com.labor.models.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "skills")
public class Skill extends AuditableEntity {

    @Column(name = "name", length = 100, nullable = false)
    private String name;

    @OneToMany(mappedBy = "skill")
    @OrderBy("position ASC")
    private List<Question> questions = new ArrayList<>();

    protected Skill() {
    }

    public Skill(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Question> getQuestions() {
        return List.copyOf(questions);
    }
}
