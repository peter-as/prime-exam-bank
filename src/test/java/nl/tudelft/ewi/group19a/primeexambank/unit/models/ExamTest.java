package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ExamTest {

    @Test
    public void constructorTest() {
        Tag tag1 = new TestTag("CSE1200", "cba43a");
        Tag tag2 = new TestTag("daisy", "438029");
        Tag tag3 = new TestTag("IO", "2379ab");
        LocalDateTime time = LocalDateTime.now();
        Exam exam1 = new TestExam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Exam exam2 = new TestExam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        assertEquals(exam1, exam2);

        Exam exam3 = new TestExam();
        Exam exam4 = new TestExam();

        assertEquals(exam3, exam4);

        assertEquals("Exam{examId=0, ownerEmail=null, " +
                "creationDate=" + time + ", " +
                "editDate=" + time + ", " +
                "title='CSE1200 Midterm', questionsCount=0, tagsCount=3}", exam1.toString());

        Exam exam5 = new Exam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Exam exam6 = new Exam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        assertEquals(exam5, exam6);
    }

    @Test
    public void hashTest() {
        Tag tag1 = new TestTag("CSE1200", "cba43a");
        Tag tag2 = new TestTag("daisy", "438029");
        Tag tag3 = new TestTag("IO", "2379ab");
        LocalDateTime time = LocalDateTime.now();
        Exam exam1 = new TestExam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Exam exam2 = new TestExam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        assertEquals(exam1.hashCode(), exam2.hashCode());

        Exam exam3 = new Exam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Exam exam4 = new Exam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        assertEquals(exam3.hashCode(), exam4.hashCode());
    }

    @Test
    public void setterTest() {
        Tag tag1 = new TestTag("CSE1200", "cba43a");
        Tag tag2 = new TestTag("daisy", "438029");
        Tag tag3 = new TestTag("IO", "2379ab");
        LocalDateTime time = LocalDateTime.now();
        Exam exam1 = new TestExam(time, time, "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Exam exam2 = new TestExam(null, null, null, null);
        exam2.setTags(List.of(tag1, tag2, tag3));
        exam2.setCreationDate(time);
        exam2.setEditDate(time);
        exam2.setTitle("CSE1200 Midterm");
        assertEquals(exam1, exam2);
    }

    @Test
    public void getterTest() {
        Tag tag1 = new TestTag("CSE1200", "cba43a");
        Tag tag2 = new TestTag("daisy", "438029");
        Tag tag3 = new TestTag("IO", "2379ab");
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(),
                "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        LocalDateTime creation = exam1.getCreationDate();
        LocalDateTime edit = exam1.getEditDate();
        String title = exam1.getTitle();
        List<Tag> tags = exam1.getTags();
        Exam exam2 = new TestExam(creation, edit, title, tags);
        assertEquals(exam1, exam2);
        assertEquals(0, exam1.getExamId());
        assertNull(exam1.getStatistics());
    }

    @Test
    public void ownerTest() {
        Tag tag1 = new TestTag("CSE1200", "cba43a");
        Tag tag2 = new TestTag("daisy", "438029");
        Tag tag3 = new TestTag("IO", "2379ab");
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(),
                "CSE1200 Midterm", List.of(tag1, tag2, tag3));

        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        assertFalse(exam1.setOwner(null));
        assertTrue(exam1.setOwner(u1));
        assertEquals(u1, exam1.getOwner());
        assertTrue(u1.getExams().contains(exam1));

        User u2 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        assertTrue(exam1.setOwner(u2));
        assertEquals(u2, exam1.getOwner());
        assertTrue(u2.getExams().contains(exam1));
        assertFalse(u1.getExams().contains(exam1));

    }

    @Test
    public void questionTest() {
        Statistics st1 = new TestStatistics(List.of(3.43f, 3.23f, 3.78f, 2.91f), 0.56f, 0.44f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Tag tag3 = new TestTag("IO", "2379ab");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2, tag3));

        assertTrue(q1.setExam(exam1));
        assertEquals(exam1.getQuestions(), List.of(q1));
        assertTrue(q1.removeFromExam());
    }

    @Test
    public void tagTest() {
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Tag tag3 = new TestTag("IO", "2379ab");
        LocalDateTime time = LocalDateTime.now();
        Exam exam1 = new TestExam(time, time, "CSE2000 Endterm", List.of(tag1, tag2, tag3));
        Exam exam2 = new TestExam(time, time, "CSE2000 Endterm", new ArrayList<>());
        assertNotEquals(exam1, exam2);
        assertTrue(exam2.addTag(tag1));
        assertTrue(exam2.addTag(tag2));
        assertTrue(exam2.addTag(tag3));
        assertEquals(exam1, exam2);
        assertFalse(exam2.addTag(tag1));
        assertEquals(exam1, exam2);
        assertTrue(exam2.removeTag(tag1));
        assertFalse(exam1.addTag(null));
        assertFalse(exam1.removeTag(null));
        assertNotEquals(exam1, exam2);

    }

    @Test
    public void toStringTest() {
        Tag tag1 = new TestTag("CSE1200", "cba43a");
        LocalDateTime time = LocalDateTime.now();
        Exam exam1 = new TestExam(time, time, "CSE1200 Midterm", null);
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, null);

        assertEquals("Exam{examId=0, ownerEmail=null, " +
                "creationDate=" + time + ", " +
                "editDate=" + time + ", " +
                "title='CSE1200 Midterm', questionsCount=0, tagsCount=0}", exam1.toString());

        exam1.setOwner(u1);
        q1.setExam(exam1);
        exam1.setTags(List.of(tag1));

        assertEquals("Exam{examId=0, ownerEmail=rich@nl.nl, " +
                "creationDate=" + time + ", " +
                "editDate=" + time + ", " +
                "title='CSE1200 Midterm', questionsCount=1, tagsCount=1}", exam1.toString());
    }
}
