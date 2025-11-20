package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class TestQuestion extends Question {

    public TestQuestion() {
        super();
    }

    public TestQuestion(LocalDateTime creationDate, LocalDateTime editDate, String descriptionEN, String descriptionNL,
                        String answerEN, String answerNL, QuestionType questionType, Statistics statistics, List<Tag> tags) {
        super(creationDate, editDate, descriptionEN, descriptionNL, answerEN, answerNL, questionType, statistics, tags);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Question question = (Question) o;
        return getQuestionId() == question.getQuestionId() &&
                Objects.equals(getOwner(), question.getOwner()) &&
                Objects.equals(getCreationDate(), question.getCreationDate()) &&
                Objects.equals(getEditDate(), question.getEditDate()) &&
                Objects.equals(getExam(), question.getExam()) &&
                Objects.equals(getDescriptionEN(), question.getDescriptionEN()) &&
                Objects.equals(getDescriptionNL(), question.getDescriptionNL()) &&
                Objects.equals(getAnswerEN(), question.getAnswerEN()) &&
                Objects.equals(getAnswerNL(), question.getAnswerNL()) &&
                getQuestionType() == question.getQuestionType() &&
                Objects.equals(getStatistics(), question.getStatistics()) &&
                Objects.equals(getTags(), question.getTags()) &&
                Objects.equals(getRelatedQuestions(), question.getRelatedQuestions()) &&
                Objects.equals(getForm(), question.getForm()) &&
                Objects.equals(getSize(), question.getSize());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getQuestionId(), getOwner(), getCreationDate(), getEditDate(), getExam(), getDescriptionEN(),
                getDescriptionNL(), getAnswerEN(), getAnswerNL(), getQuestionType(),
                getStatistics(), getTags(), getRelatedQuestions(), getForm(), getSize());
    }
}
