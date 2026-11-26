package br.com.labor.models;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import br.com.labor.models.Account;
import br.com.labor.models.AccountType;
import br.com.labor.models.Skill;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/** Freelance worker (legacy model {@code User}). */
@Entity
@Table(name = "workers")
public class Worker extends Account {

    @Column(name = "username", length = 50, nullable = false)
    private String username;

    /** Digits only. */
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "cpf", length = 11, nullable = false, columnDefinition = "char(11)")
    private String cpf;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "photo_path")
    private String photoPath;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "worker_skills",
            joinColumns = @JoinColumn(name = "worker_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new LinkedHashSet<>();

    @Override
    public AccountType type() {
        return AccountType.WORKER;
    }

    @Override
    public String getPicturePath() {
        return photoPath;
    }

    @Override
    public void setPicturePath(String picturePath) {
        this.photoPath = picturePath;
    }

    public void replaceSkills(Collection<Skill> newSkills) {
        skills.clear();
        skills.addAll(newSkills);
    }

    public boolean removeSkill(Skill skill) {
        return skills.remove(skill);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }

    public Set<Skill> getSkills() {
        return Set.copyOf(skills);
    }
}
