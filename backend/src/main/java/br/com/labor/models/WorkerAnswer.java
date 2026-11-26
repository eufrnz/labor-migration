package br.com.labor.models;

import br.com.labor.models.AuditableEntity;
import br.com.labor.models.Worker;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Option chosen by a worker for a question (legacy {@code UserHabilidadePergunta}). */
@Entity
@Table(name = "worker_answers")
public class WorkerAnswer extends AuditableEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "worker_id", nullable = false)
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "option_id", nullable = false)
    private QuestionOption option;

    protected WorkerAnswer() {
    }

    public WorkerAnswer(Worker worker, QuestionOption option) {
        this.worker = worker;
        this.question = option.getQuestion();
        this.option = option;
    }

    public void changeOption(QuestionOption newOption) {
        if (!newOption.belongsTo(question)) {
            throw new IllegalArgumentException("Option does not belong to the answered question");
        }
        this.option = newOption;
    }

    public Worker getWorker() {
        return worker;
    }

    public Question getQuestion() {
        return question;
    }

    public QuestionOption getOption() {
        return option;
    }
}
