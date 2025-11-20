package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CourseTest {

    @Test
    public void constructorTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c2 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        assertEquals(c1, c2);
        String expected = "Course{courseId='CSE2000', userPermissions=[], exams=[Exam{examId=0, " +
                "ownerEmail=null, creationDate=" + exam1.getCreationDate().toString() + ", editDate=" +
                exam1.getEditDate().toString() + ", title='CSE2000 Endterm', questionsCount=0, tagsCount=2}], " +
                "tags=[Tag{name='CSE2000', colour='fac4ed'}, Tag{" +
                "name='daisy', colour='adce12'}]}";
        assertEquals(expected, c1.toString());


        Course c5 = new Course("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c6 = new Course("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        assertEquals(c5, c6);
    }

    @Test
    public void hashTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c2 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        assertEquals(c1.hashCode(), c2.hashCode());

        Course c3 = new Course("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c4 = new Course("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));

        assertEquals(c3.hashCode(), c4.hashCode());
    }

    @Test
    public void setterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c2 = new TestCourse("CSE2000", null, null, List.of(q1));
        c2.setExams(List.of(exam1));
        c2.setTags(List.of(tag1, tag2));
        assertEquals(c1, c2);
    }

    @Test
    public void getterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        String courseId = c1.getCourseId();
        List<Exam> exams = c1.getExams();
        List<Tag> tags = c1.getTags();
        List<Question> questions = c1.getQuestions();
        Course c2 = new TestCourse(courseId, exams, tags, questions);
        assertEquals(c1, c2);
    }

    @Test
    public void participantTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User u1 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
            new ArrayList<>(), new ArrayList<>());
        u1.addCourse(c1);

        assertEquals(List.of(u1), c1.getParticipants());
        u1.addCourse(c1);
        assertEquals(List.of(u1), c1.getParticipants());
        u1.removeCourse(c1);
        assertEquals(new ArrayList<>(), c1.getParticipants());
        u1.removeCourse(c1);
        assertEquals(new ArrayList<>(), c1.getParticipants());
    }

    @Test
    public void examTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c2 = new TestCourse("CSE2000", new ArrayList<>(), List.of(tag1, tag2), List.of(q1));
        assertNotEquals(c1, c2);
        assertTrue(c2.addExam(exam1));
        assertEquals(c1, c2);
        assertFalse(c2.addExam(exam1));
        assertFalse(c2.addExam(null));
        assertEquals(c1, c2);
        assertTrue(c2.removeExam(exam1));
        assertFalse(c2.removeExam(null));
        assertEquals(c2.getExams(), new ArrayList<Exam>());
    }

    @Test
    public void questionTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c2 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), new ArrayList<>());
        assertNotEquals(c1, c2);
        assertTrue(c2.addQuestion(q1));
        assertEquals(c1, c2);
        assertFalse(c2.addQuestion(q1));
        assertEquals(c1, c2);
        assertFalse(c2.addQuestion(null));
        assertTrue(c2.removeQuestion(q1));
        assertFalse(c2.removeQuestion(null));
        assertEquals(c2.getQuestions(), new ArrayList<Question>());
        assertFalse(c2.hasQuestion(q1));
    }

    @Test
    public void tagTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        Course c2 = new TestCourse("CSE2000", List.of(exam1), new ArrayList<>(), List.of(q1));
        assertNotEquals(c1, c2);
        assertTrue(c2.addTag(tag1));
        assertTrue(c2.addTag(tag2));
        assertFalse(c2.addTag(null));
        assertEquals(c1, c2);
        assertFalse(c2.addTag(tag1));
        assertEquals(c1, c2);
        assertTrue(c2.removeTag(tag1));
        assertFalse(c2.removeTag(null));
        assertEquals(c2.getTags(), List.of(tag2));
    }


}
