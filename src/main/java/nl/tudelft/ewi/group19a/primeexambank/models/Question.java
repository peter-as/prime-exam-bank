package nl.tudelft.ewi.group19a.primeexambank.models;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import org.hibernate.proxy.HibernateProxy;

import java.time.LocalDateTime;
import java.util.*;

@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property  = "id"
)
@Entity
@Table(name = "question")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int questionId;

    @ManyToOne
    @JoinColumn(name = "user_email")
    private User owner;

    @Column(name = "creation_date")
    private LocalDateTime creationDate;

    @Column(name = "edit_date")
    private LocalDateTime editDate;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "exam_id")
    private Exam exam;

    @Column(name = "description_en", length = 4000)
    private String descriptionEN;

    @Column(name = "description_nl", length = 4000)
    private String descriptionNL;

    @Column(name = "answer_en", length = 4000)
    private String answerEN;

    @Column(name = "answer_nl", length = 4000)
    private String answerNL;

    @Enumerated(EnumType.STRING)
    private QuestionType questionType;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "statistics_id")
    private Statistics statistics;

    @ManyToMany
    @JoinTable(
            name = "question_tag",
            joinColumns = @JoinColumn(name = "question_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @OrderColumn(name = "tag_order_question")
    private List<Tag> tags;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "related_questions_id")
    private RelatedQuestions relatedQuestions;

    @Column(name = "size")
    private int size;

    @Column(name = "form", length = 4000)
    private String form;

    /**
     * Empty constructor for Question
     */
    protected Question() {}

    /**
     * Constructs a Question object with specified parameters
     *
     * @param creationDate      the creation date of the question
     * @param editDate          the edit date of the question
     * @param descriptionEN     the English description of the question
     * @param descriptionNL     the Dutch description of the question
     * @param answerEN          the English answer of the question
     * @param answerNL          the Dutch answer for this question
     * @param questionType      the question type for this question
     * @param statistics        the statistics computed for this question
     * @param tags              the tags for this question
     */
    public Question(LocalDateTime creationDate, LocalDateTime editDate,
                    String descriptionEN, String descriptionNL, String answerEN, String answerNL,
                    QuestionType questionType, Statistics statistics,
                    List<Tag> tags) {
        this.creationDate = creationDate;
        this.editDate = editDate;
        this.descriptionEN = descriptionEN;
        this.descriptionNL = descriptionNL;
        this.answerEN = answerEN;
        this.answerNL = answerNL;
        this.questionType = questionType;
        this.statistics = statistics;
        this.tags = tags;
        this.exam = null;
        this.owner = null;
        this.relatedQuestions = null;
        this.size = 3;
        this.form = "";
    }

    /**
     * Retrieves the ID of the question
     *
     * @return the ID of the question
     */
    public int getQuestionId() {
        return questionId;
    }

    /**
     * Retrieves the owner of the question; the one who created it
     *
     * @return the owner of the question
     */
    public User getOwner() {
        return owner;
    }

    /**
     * Sets the owner of the question.
     * Ensures synchronization between owner and question
     *
     * @param owner the owner of the question
     */
    public boolean setOwner(User owner) {
        if (owner == null) return false;
        if (this.owner != null) {
            this.owner.removeQuestion(this);
        }
        this.owner = owner;
        return owner.addQuestion(this);
    }

    /**
     * Retrieves the creation date of the question
     *
     * @return  the
     */
    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    /**
     * Sets a new creation date to this question
     *
     * @param creationDate the new creation date
     */
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    /**
     * Retrieves the date of when the question was last edited
     *
     * @return  the edit date of the question
     */
    public LocalDateTime getEditDate() {
        return editDate;
    }

    /**
     * Sets a new edit date to this question
     *
     * @param editDate the new edit date for this question
     */
    public void setEditDate(LocalDateTime editDate) {
        this.editDate = editDate;
    }

    /**
     * Retrieves the exam the question's part of
     *
     * @return the exam that contains this question
     */
    public Exam getExam() {
        return exam;
    }

    /**
     * Sets the exam in which the question's part of.
     * Ensures synchronization between exam and question
     *
     * @param exam the exam which contains the question
     *
     * @return  true if successfully set, false otherwise
     */
    public boolean setExam(Exam exam) {
        if (exam == null) return false;

        Exam oldExam = this.exam;
        this.exam = exam;

        if (oldExam != null) {
            oldExam.removeQuestion(this);
        }
        return exam.addQuestion(this);
    }

    /**
     * Removes the question from its exam
     *
     * @return if it was removed successfully
     */
    public boolean removeFromExam() {
        if (exam == null) {
            return false;
        }
        exam.removeQuestion(this);
        exam = null;
        return true;
    }


    /**
     * Retrieves the English description of the question
     *
     * @return  the English description of the question
     */
    public String getDescriptionEN() {
        return descriptionEN;
    }

    /**
     * Sets the English description of the question
     *
     * @param descriptionEN the new English description
     */
    public void setDescriptionEN(String descriptionEN) {
        this.descriptionEN = descriptionEN;
    }

    /**
     * Retrieves the Dutch description of the question
     *
     * @return the Dutch description of the question
     */
    public String getDescriptionNL() {
        return descriptionNL;
    }

    /**
     * Sets the Dutch description of the question
     *
     * @param descriptionNL the new Dutch description
     */
    public void setDescriptionNL(String descriptionNL) {
        this.descriptionNL = descriptionNL;
    }

    /**
     * Retrieves the English answer to this question
     *
     * @return the English answer for this question
     */
    public String getAnswerEN() {
        return answerEN;
    }

    /**
     * Sets the English answer for this question
     *
     * @param answerEN the new English answer
     */
    public void setAnswerEN(String answerEN) {
        this.answerEN = answerEN;
    }

    /**
     * Retrieves the Dutch answer to this question
     *
     * @return the Dutch answer to this question
     */
    public String getAnswerNL() {
        return answerNL;
    }

    /**
     * Sets the Dutch answer for this question
     *
     * @param answerNL  the new Dutch answer
     */
    public void setAnswerNL(String answerNL) {
        this.answerNL = answerNL;
    }

    /**
     * Retrieves the question type of this question
     * It can be an MCQ, open question, box, or latex as question type
     *
     * @return the question type
     */
    public QuestionType getQuestionType() {
        return questionType;
    }

    /**
     * Sets the question type for this question
     *
     * @param questionType the new question type
     */
    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    /**
     * Retrieves the statistics received for this question
     *
     * @return the statistics of the question
     */
    public Statistics getStatistics() {
        return statistics;
    }

    /**
     * Sets the statistics of the question
     *
     * @param statistics    the new statistics
     */
    public void setStatistics(Statistics statistics) {
        this.statistics = statistics;
    }

    /**
     * Retrieves a list of tags for the question
     *
     * @return  the list of tags for the question
     */
    public List<Tag> getTags() {
        return tags;
    }

    /**
     * Sets a list of tags for the question
     *
     * @param tags the new list of tags
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    /**
     * Adds a tag to the list of tags for this question
     *
     * @param tag   the new tag to add
     *
     * @return  true if successfully added, false otherwise
     */
    public boolean addTag(Tag tag) {
        if (tag == null) return false;
        if (!tags.contains(tag)) {
            tags.add(tag);
            return true;
        }
        return false;
    }

    /**
     * Removes a tag from the list of tags for this question
     *
     * @param tag the tag to be removed
     *
     * @return  true if successfully removed, false otherwise
     */
    public boolean removeTag(Tag tag) {
        if (tag == null) return false;
        return tags.remove(tag);
    }

    /**
     * Sets the group of questions this question is part of DO NOT CALL THIS METHOD
     *
     * @param relatedQuestions the group of questions
     */
    public void setRelatedQuestions(RelatedQuestions relatedQuestions) {
        this.relatedQuestions = relatedQuestions;
    }

    /**
     * Gets the other versions of questions that are related to the current question
     *
     * @return  a list of other versions for this question
     */
    public RelatedQuestions getRelatedQuestions() {
        return relatedQuestions;
    }

    /**
     * Getter for the form size
     *
     * @return the size of the form
     */
    public int getSize() {
        return size;
    }

    /**
     * Getter for the form
     *
     * @return the form's text
     */
    public String getForm() {
        return form;
    }

    /**
     * Setter for the size of the form
     *
     * @param size the new size
     */
    public void setSize(int size) {
        this.size = size;
    }

    /**
     * Setter for the form text
     *
     * @param form the new text
     */
    public void setForm(String form) {
        this.form = form;
    }

    /**
     * Creates a duplicate of the question with a different owner, no exam, and no statistics, and updates related questions
     *
     * @param user the new owner
     * @return the new question
     */
    public Question duplicate(User user) {
        List<Tag> newTags = new ArrayList<>(tags);
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(),
                descriptionEN, descriptionNL, answerEN, answerNL, questionType,
                null, newTags);
        question.setOwner(user);
        relatedQuestions.addRelatedQuestion(question);
        question.setForm(form);
        question.setSize(size);
        return question;
    }

    /**
     * Equals method to determine whether another object is equal to the question
     *
     * @param o the other object to compare to
     *
     * @return true iff the two objects are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> ooEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o)
                .getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this)
                .getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != ooEffectiveClass) return false;
        Question question = (Question) o;
        return Objects.equals(getQuestionId(), question.getQuestionId());
    }

    /**
     * Generates a hash value for this question
     *
     * @return  the hash value for this question
     */
    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    /**
     * Generates a string for this question
     *
     * @return  the string format of this question
     */
    @Override
    public String toString() {
        return "Question{" +
                "questionId=" + questionId +
                ", ownerEmail=" + (owner != null ? owner.getEmail() : "null") +
                ", creationDate=" + creationDate +
                ", editDate=" + editDate +
                ", examId=" + (exam != null ? exam.getExamId() : "null") +
                ", descriptionEN='" + descriptionEN + '\'' +
                ", descriptionNL='" + descriptionNL + '\'' +
                ", questionType=" + questionType +
                ", statisticsId=" + (statistics != null ? statistics.getStatisticsId() : "null") +
                ", tagsCount=" + (tags != null ? tags.size() : 0) +
                ", relatedQuestionsCount=" + (relatedQuestions != null ? relatedQuestions.getQuestionGroup().size() : 0) +
                ", form=" + form +
                ", size=" + size +
                '}';
    }
}
