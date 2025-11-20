package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class QuestionTypeTest {
    @Test
    public void enumTypeTest() {
        assertEquals("Multiple Choice", QuestionType.MCQ.getLabel());
        assertEquals("Open Question", QuestionType.OPEN.getLabel());
        assertEquals("Box", QuestionType.BOX.getLabel());
        assertEquals("Custom", QuestionType.LATEX.getLabel());
    }

    @Test
    public void valueTest() {
        assertEquals(QuestionType.MCQ, QuestionType.valueOf("MCQ"));
        assertEquals(QuestionType.OPEN, QuestionType.valueOf("OPEN"));
        assertEquals(QuestionType.BOX, QuestionType.valueOf("BOX"));
        assertEquals(QuestionType.LATEX, QuestionType.valueOf("LATEX"));
    }
}
