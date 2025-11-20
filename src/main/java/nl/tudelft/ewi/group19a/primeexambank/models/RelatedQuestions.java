package nl.tudelft.ewi.group19a.primeexambank.models;

import jakarta.persistence.*;
import org.hibernate.proxy.HibernateProxy;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Entity
@Table(name = "related_questions")
public class RelatedQuestions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @OneToMany(mappedBy = "relatedQuestions")
    @OrderColumn(name = "question_order_relatedQuestions")
    private List<Question> questionGroup;

    /**
     * Constructor for RelatedQuestions
     */
    public RelatedQuestions() {
        this.questionGroup = new ArrayList<>();
    }

    /**
     * Getter for id of RelatedQuestions
     *
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Adds a question to the group of questions
     *
     * @param question the question to add
     *
     * @return if it was successful
     */
    public boolean addRelatedQuestion(Question question) {
        if (!questionGroup.contains(question) && question.getRelatedQuestions() == null) {
            question.setRelatedQuestions(this);
            questionGroup.add(question);
            return true;
        }
        return false;
    }

    /**
     * Removes a question from the group
     *
     * @param question the question to remove
     * @return if it was successful or not
     */
    public boolean removeRelatedQuestion(Question question) {
        if (questionGroup.remove(question)) {
            question.setRelatedQuestions(null);
            return true;
        }
        return false;
    }

    /**
     * Getter for the list of questions
     *
     * @return the list of questions
     */
    public List<Question> getQuestionGroup() {
        return this.questionGroup;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> ooEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o)
                .getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this)
                .getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != ooEffectiveClass) return false;
        RelatedQuestions relatedQuestions = (RelatedQuestions) o;
        return Objects.equals(getId(), relatedQuestions.getId());
    }

    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "RelatedQuestions{" +
                "id=" + id +
                ", questionGroup=" + questionGroup +
                '}';
    }
}
