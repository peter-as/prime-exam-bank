package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

public class QuestionTest {

    @Test
    public void constructorTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new TestQuestion(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q2 = new TestQuestion(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        assertEquals(q1, q2);

        Question q3 = new TestQuestion();
        Question q4 = new TestQuestion();
        assertEquals(q3, q4);
        assertEquals("Question{questionId=0, ownerEmail=null, creationDate=null, editDate=null, examId=null," +
                " descriptionEN='null', descriptionNL='null', questionType=null, statisticsId=null, tagsCount=0, " +
                "relatedQuestionsCount=0, form=null, size=0}", q3.toString());
        assertEquals(0, q1.getQuestionId());

        Question q5 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q6 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));

        assertEquals(q5, q6);
    }

    @Test
    public void hashTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new TestQuestion(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q2 = new TestQuestion(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        assertEquals(q1.hashCode(), q2.hashCode());

        Question q3 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q4 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        assertEquals(q3.hashCode(), q4.hashCode());
    }

    @Test
    public void setterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new TestQuestion(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q2 = new TestQuestion(null, null, null, null, null,
                null, null, null, null);
        q2.setCreationDate(time);
        q2.setEditDate(time);
        q2.setDescriptionEN("English Description");
        q2.setDescriptionNL("Dutch Description");
        q2.setAnswerEN("English Answer");
        q2.setAnswerNL("Dutch Answer");
        q2.setQuestionType(QuestionType.MCQ);
        q2.setStatistics(st1);
        q2.setTags(List.of(tag1, tag2));
        assertEquals(q1, q2);
    }

    @Test
    public void getterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q2 = new TestQuestion(q1.getCreationDate(), q1.getEditDate(), q1.getDescriptionEN(),
                q1.getDescriptionNL(), q1.getAnswerEN(), q1.getAnswerNL(), q1.getQuestionType(),
                q1.getStatistics(), q1.getTags());
        assertEquals(q1, q2);
    }

    @Test
    public void ownerTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        User u1 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        User u2 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        assertTrue(q1.setOwner(u1));
        assertFalse(q1.setOwner(null));
        assertEquals(u1, q1.getOwner());
        assertTrue(q1.setOwner(u2));
        assertEquals(u2, q1.getOwner());
        assertFalse(u1.getQuestions().contains(q1));

    }

    @Test
    public void examTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE1200 Midterm", List.of(tag1, tag2));
        Exam exam2 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        assertTrue(q1.setExam(exam1));
        assertEquals(exam1, q1.getExam());
        assertTrue(q1.setExam(exam2));
        assertFalse(q1.setExam(null));
        assertEquals(exam2, q1.getExam());
        assertTrue(q1.removeFromExam());
        assertNull(q1.getExam());
        assertFalse(q1.removeFromExam());
    }

    @Test
    public void tagTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, new ArrayList<>());
        assertTrue(q1.addTag(tag1));
        assertTrue(q1.addTag(tag2));
        assertFalse(q1.addTag(null));
        assertEquals(List.of(tag1, tag2), q1.getTags());
        assertFalse(q1.addTag(tag1));
        assertEquals(List.of(tag1, tag2), q1.getTags());
        assertTrue(q1.removeTag(tag1));
        assertFalse(q1.removeTag(null));
        assertEquals(List.of(tag2), q1.getTags());
    }

    @Test
    public void relatedTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        RelatedQuestions related = new TestRelatedQuestions();
        related.addRelatedQuestion(q1);
        assertEquals(related, q1.getRelatedQuestions());
    }

    @Test
    public void duplicateTest() {
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of(tag1, tag2));
        q1.setSize(4);
        q1.setForm("A B C D");
        RelatedQuestions related = new TestRelatedQuestions();
        related.addRelatedQuestion(q1);
        User u1 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        Question question = q1.duplicate(u1);
        q1.setOwner(u1);
        question.setCreationDate(q1.getCreationDate());
        question.setEditDate(q1.getEditDate());
        assertTrue(q1.getQuestionId() == question.getQuestionId() &&
                Objects.equals(q1.getOwner(), question.getOwner()) &&
                Objects.equals(q1.getCreationDate(), question.getCreationDate()) &&
                Objects.equals(q1.getEditDate(), question.getEditDate()) &&
                Objects.equals(q1.getExam(), question.getExam()) &&
                Objects.equals(q1.getDescriptionEN(), question.getDescriptionEN()) &&
                Objects.equals(q1.getDescriptionNL(), question.getDescriptionNL()) &&
                Objects.equals(q1.getAnswerEN(), question.getAnswerEN()) &&
                Objects.equals(q1.getAnswerNL(), question.getAnswerNL()) &&
                q1.getQuestionType() == question.getQuestionType() &&
                Objects.equals(q1.getStatistics(), question.getStatistics()) &&
                Objects.equals(q1.getTags(), question.getTags()) &&
                Objects.equals(q1.getRelatedQuestions(), question.getRelatedQuestions()) &&
                Objects.equals(q1.getForm(), question.getForm()) &&
                Objects.equals(q1.getSize(), question.getSize()));
        assertEquals(question.getSize(), 4);
        assertEquals(question.getForm(), "A B C D");
    }

    @Test
    public void toStringTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new TestQuestion(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, null);
        assertEquals("Question{questionId=0, ownerEmail=null, creationDate=" + time +
                ", editDate=" + time + ", examId=null, descriptionEN='English Description', descriptionNL='Dutch Description', " +
                "questionType=MCQ, statisticsId=null, tagsCount=0, relatedQuestionsCount=0, form=, size=3}",
                q1.toString());

        User u1 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE1200 Midterm", List.of(tag1));
        RelatedQuestions related = new TestRelatedQuestions();

        q1.setOwner(u1);
        q1.setExam(exam1);
        q1.setStatistics(st1);
        q1.setTags(List.of(tag1));
        related.addRelatedQuestion(q1);

        assertEquals("Question{questionId=0, ownerEmail=admin@tudelft.nl, creationDate=" + time + ", " +
                "editDate=" + time + ", examId=0, descriptionEN='English Description', " +
                "descriptionNL='Dutch Description', questionType=MCQ, statisticsId=0, tagsCount=1, " +
                "relatedQuestionsCount=1, form=, size=3}", q1.toString());

    }
}
