package nl.tudelft.ewi.group19a.primeexambank.services;

import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * This class is used to store the "shopping cart" for an exam in progress
 */
public class QuestionCart {
    private Exam exam;
    private List<Question> questions;
    private boolean minimized;

    public QuestionCart(Exam exam) {
        this.exam = exam;
        this.questions = new ArrayList<Question>();
        this.minimized = false;
    }

    public void setExam(Exam exam) {
        this.exam = exam;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public Exam getExam() {
        return exam;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public boolean isMinimized() {
        return minimized;
    }

    public void setMinimized(boolean minimized) {
        this.minimized = minimized;
    }

    public boolean addQuestion(Question question) {
        if (questions.contains(question)) {
            return false;
        }
        return questions.add(question);
    }

    public Question removeQuestionById(int questionId) {
        for (Question q : questions) {
            if (q.getQuestionId() == questionId) {
                questions.remove(q);
                return q;
            }
        }
        return null;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        QuestionCart that = (QuestionCart) o;
        return minimized == that.minimized && Objects.equals(exam, that.exam) && Objects.equals(questions, that.questions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(exam, questions, minimized);
    }
}
