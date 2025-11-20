package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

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
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        User u2 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));

        assertEquals(u1, u2);
        User u3 = new TestUser();
        User u4 = new TestUser();
        assertEquals(u3, u4);
        assertEquals("User{email='rich@nl.nl', name='Richard TU Delft', " +
                "admin=false, coursesCount=1, examsCount=0, questionsCount=0, favouriteExamsCount=1, " +
                "favouriteQuestionsCount=1}", u1.toString());

        User u5 = new User("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        User u6 = new User("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        assertEquals(u5, u6);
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
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        User u2 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));

        assertEquals(u1.hashCode(), u2.hashCode());

        User u3 = new User("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        User u4 = new User("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        assertEquals(u3.hashCode(), u4.hashCode());
    }

    @Test
    public void setterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        User u2 = new TestUser(null, null, true,
                null, null, null);
        u2.setEmail("rich@nl.nl");
        u2.setName("Richard TU Delft");
        u2.setAdmin(false);
        u2.setFavouriteExams(List.of(exam1));
        u2.setFavouriteQuestions(List.of(q1));
        u2.addCourse(c1);
        assertEquals(u1, u2);
    }

    @Test
    public void getterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), List.of(q1));
        User u2 = new TestUser(u1.getEmail(), u1.getName(), u1.isAdmin(),
                u1.getCourses(), u1.getFavouriteExams(), u1.getFavouriteQuestions());
        assertEquals(u1, u2);
    }

    @Test
    public void questionTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), List.of(exam1), new ArrayList<>());
        User u2 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        q1.setOwner(u1);
        assertTrue(u1.getQuestions().contains(q1));
        q1.setOwner(u2);
        assertTrue(u2.getQuestions().contains(q1));
        assertFalse(u1.getQuestions().contains(q1));
        assertTrue(u2.addFavouriteQuestion(q1));
        assertFalse(u2.addFavouriteQuestion(q1));
        assertFalse(u2.addFavouriteQuestion(null));
        assertTrue(u2.getFavouriteQuestions().contains(q1));
        assertTrue(u2.removeFavouriteQuestion(q1));
        assertFalse(u2.getFavouriteQuestions().contains(q1));
        assertFalse(u2.removeFavouriteQuestion(null));
    }

    @Test
    public void examTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Tag tag3 = new TestTag("IO", "2379ab");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(),
                "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(c1), new ArrayList<>(), List.of(q1));
        User u2 = new TestUser("admin@tudelft.nl", "John Admin", true, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        exam1.setOwner(u1);
        assertTrue(u1.getExams().contains(exam1));
        exam1.setOwner(u2);
        assertTrue(u2.getExams().contains(exam1));
        assertFalse(u1.getExams().contains(exam1));
        assertTrue(u2.addFavouriteExam(exam1));
        assertFalse(u2.addFavouriteExam(exam1));
        assertFalse(u2.addFavouriteExam(null));
        assertTrue(u2.getFavouriteExams().contains(exam1));
        assertTrue(u2.removeFavouriteExam(exam1));
        assertFalse(u2.getFavouriteExams().contains(exam1));
        assertFalse(u2.removeFavouriteExam(null));
    }

    @Test
    public void courseTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new TestTag("CSE2000", "fac4ed");
        Tag tag2 = new TestTag("daisy", "adce12");
        Tag tag3 = new TestTag("IO", "2379ab");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1));
        Exam exam1 = new TestExam(LocalDateTime.now(), LocalDateTime.now(),
                "CSE1200 Midterm", List.of(tag1, tag2, tag3));
        Course c1 = new TestCourse("CSE2000", List.of(exam1), List.of(tag1, tag2), List.of(q1));
        User u1 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        User u2 = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        assertTrue(u1.addCourse(c1));
        assertTrue(u1.getCourses().contains(c1));
        assertTrue(u2.addCourse(c1));
        assertEquals(u1, u2);
        assertFalse(u1.addCourse(c1));
        assertFalse(u1.addCourse(null));
        assertTrue(u1.removeCourse(c1));
        assertEquals(List.of(), u1.getCourses());
        assertFalse(u1.removeCourse(c1));
        assertFalse(u1.removeCourse(null));
    }
}
