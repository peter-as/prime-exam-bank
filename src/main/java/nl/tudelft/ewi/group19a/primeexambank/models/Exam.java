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
@Table(name = "exam")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int examId;

    @ManyToOne
    @JoinColumn(name = "user_email")
    private User owner;

    @Column(name = "creation_date")
    private LocalDateTime creationDate;

    @Column(name = "edit_date")
    private LocalDateTime editDate;

    @Column(name = "title")
    private String title;

    @OneToMany(mappedBy = "exam", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @OrderColumn(name = "question_order_exam")
    private List<Question> questions;

    @ManyToMany
    @JoinTable(
            name = "exam_tag",
            joinColumns = @JoinColumn(name = "exam_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @OrderColumn(name = "tag_order_exam")
    private List<Tag> tags;

    /**
     * Default constructor of Exam
     */
    protected Exam() {}

    /**
     * Constructs an Exam object using specified exam ID, owner, creation date, edit date, title, list of questions,
     * and list of tags
     *
     * @param creationDate  the creation date of the exam
     * @param editDate      the edit date of the exam
     * @param title         the title of the exam
     * @param tags          the list of tags for this exam
     */
    public Exam(LocalDateTime creationDate, LocalDateTime editDate, String title, List<Tag> tags) {
        this.creationDate = creationDate;
        this.editDate = editDate;
        this.title = title;
        this.tags = tags;
        this.owner = null;
        this.questions = new ArrayList<Question>();
    }

    /**
     * Constructs an Exam object for testing purposes. It includes a specified list of questions.
     *
     * @param creationDate  the creation date of the exam
     * @param editDate      the last edit date of the exam
     * @param title         the title of the exam
     * @param tags          the list of tags for this exam
     * @param questions     the list of questions that are part of this exam
     */
    public Exam(LocalDateTime creationDate, LocalDateTime editDate, String title, List<Tag> tags, List<Question> questions) {
        this.creationDate = creationDate;
        this.editDate = editDate;
        this.title = title;
        this.tags = tags;
        this.owner = null;
        this.questions = questions;
    }

    /**
     * Retrieves the exam ID for this exam
     *
     * @return the exam ID for this exam
     */
    public int getExamId() {
        return examId;
    }

    /**
     * Retrieves the owner of this exam
     *
     * @return the owner of this exam
     */
    public User getOwner() {
        return owner;
    }

    /**
     * Sets a new owner to this exam
     * Ensures synchronization between owner and exam
     *
     * @param owner the new owner
     */
    public boolean setOwner(User owner) {
        if (owner == null) return false;
        if (this.owner != null) {
            this.owner.removeExam(this);
        }
        this.owner = owner;
        return owner.addExam(this);
    }

    /**
     * Retrieves the creation date of this exam
     *
     * @return the creation date of this exam
     */
    public LocalDateTime getCreationDate() {
        return creationDate;
    }

    /**
     * Sets the creation date of this exam
     *
     * @param creationDate the new creation date
     */
    public void setCreationDate(LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    /**
     * Retrieves the edit date of this exam
     *
     * @return the new edit date
     */
    public LocalDateTime getEditDate() {
        return editDate;
    }

    /**
     * Sets the edit date of this exam
     *
     * @param editDate the new edit date
     */
    public void setEditDate(LocalDateTime editDate) {
        this.editDate = editDate;
    }

    /**
     * Retrieves the title of this exam
     *
     * @return the title of this exam
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title of this exam
     *
     * @param title the new title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Retrieves a list of questions for this exam
     *
     * @return the list of questions in this exam
     */
    public List<Question> getQuestions() {
        return questions;
    }

    /**
     * Adds a new question to the list of questions for this exam
     * Synchronization of relation between exams and questions happens on the question side. Do NOT call this method!
     *
     * @param question the new question to add
     *
     * @return  true if successfully added, false otherwise
     */
    boolean addQuestion(Question question) {
        return questions.add(question);
    }

    /**
     * Swaps two questions in the question list of the exam.

     * @param questionIndex1 index of the first question.
     * @param questionIndex2 index of the second question.
     * @return true if successfully swapped, false otherwise
     */
    public boolean swapQuestions(Integer questionIndex1, Integer questionIndex2) {
        // TODO: Test this method
        List<Question> questionList = this.questions;
        if (questionList == null) return false;

        int sizeQuestionList = questionList.size();

        if (sizeQuestionList == 0 ||
                questionIndex1 >= sizeQuestionList ||
                questionIndex2 >= sizeQuestionList) {
            return false;
        }

        Question tempQuestion = questionList.get(questionIndex1);
        questionList.set(questionIndex1, questionList.get(questionIndex2));
        questionList.set(questionIndex2, tempQuestion);
        return true;
    }

    /**
     * Removes a specified question from the list of questions for this exam
     * Synchronization of relation between exams and questions happens on the question side. Do NOT call this method!
     *
     * @param question the question to be removed
     *
     * @return  true if successfully removed, false otherwise
     */
    boolean removeQuestion(Question question) {
        return questions.remove(question);
    }

    /**
     * Retrieves a list of tags for this exam
     *
     * @return the list of tags in this exam
     */
    public List<Tag> getTags() {
        return tags;
    }

    /**
     * Sets a list of tags for this exam
     *
     * @param tags the new list of tags
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    /**
     * Adds a new tag to the list of tags for this exam
     *
     * @param tag the new tag to add
     *
     * @return true if tag's successfully added, false otherwise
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
     * Removes a specified tag from the list of tags in this exam
     *
     * @param tag the tag to be removed
     *
     * @return true if tag's successfully removed, false otherwise
     */
    public boolean removeTag(Tag tag) {
        if (tag == null) return false;
        return tags.remove(tag);
    }

    // TODO: implement method to get and set statistics for this exam
    public Statistics getStatistics() {
        return null;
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
        Exam exam = (Exam) o;
        return Objects.equals(getExamId(), exam.getExamId());
    }

    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "Exam{" +
                "examId=" + examId +
                ", ownerEmail=" + (owner != null ? owner.getEmail() : "null") +
                ", creationDate=" + creationDate +
                ", editDate=" + editDate +
                ", title='" + title + '\'' +
                ", questionsCount=" + questions.size() +
                ", tagsCount=" + (tags != null ? tags.size() : 0) +
                '}';
    }


}
