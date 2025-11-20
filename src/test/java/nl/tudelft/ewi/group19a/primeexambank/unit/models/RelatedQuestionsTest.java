package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RelatedQuestionsTest {
    @Test
    public void constructorTest() {
        RelatedQuestions r1 = new TestRelatedQuestions();
        RelatedQuestions r2 = new TestRelatedQuestions();
        assertEquals(r1, r2);

        assertEquals(0, r1.getId());
        assertEquals("RelatedQuestions{id=0, questionGroup=[]}", r1.toString());

        RelatedQuestions r3 = new RelatedQuestions();
        RelatedQuestions r4 = new RelatedQuestions();

        assertEquals(r3, r4);
    }

    @Test
    public void hashTest() {
        RelatedQuestions r1 = new TestRelatedQuestions();
        RelatedQuestions r2 = new TestRelatedQuestions();
        assertEquals(r1.hashCode(), r2.hashCode());

        RelatedQuestions r3 = new RelatedQuestions();
        RelatedQuestions r4 = new RelatedQuestions();
        assertEquals(r3.hashCode(), r4.hashCode());
    }

    @Test
    public void addTest() {
        RelatedQuestions r1 = new TestRelatedQuestions();
        RelatedQuestions r2 = new TestRelatedQuestions();
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        assertTrue(r1.addRelatedQuestion(q1));
        assertEquals(r1, q1.getRelatedQuestions());
        assertEquals(1, r1.getQuestionGroup().size());
        assertFalse(r1.addRelatedQuestion(q1));
        assertFalse(r2.addRelatedQuestion(q1));
        assertEquals(1, r1.getQuestionGroup().size());
    }

    @Test
    public void removeTest() {
        RelatedQuestions r1 = new TestRelatedQuestions();
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q2 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        assertTrue(r1.addRelatedQuestion(q1));
        assertEquals(r1, q1.getRelatedQuestions());
        assertEquals(1, r1.getQuestionGroup().size());
        assertFalse(r1.removeRelatedQuestion(q2));
        assertEquals(1, r1.getQuestionGroup().size());
        assertTrue(r1.removeRelatedQuestion(q1));
        assertEquals(0, r1.getQuestionGroup().size());
    }
}
