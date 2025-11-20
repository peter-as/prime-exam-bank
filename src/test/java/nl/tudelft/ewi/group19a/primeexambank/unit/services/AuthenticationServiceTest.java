package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.ExamRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthenticationServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ExamRepository examRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    public void authenticateUserReturnsNoUser() {
        Permission expected = Permission.NOUSER;
        Permission result = authenticationService.authenticateUser(null);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateUserReturnsRead() {
        User user = new User("email", "first name", false,
                List.of(), List.of(), List.of());
        Permission expected = Permission.READ;
        Permission result = authenticationService.authenticateUser(user);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateCourseReturnsNoUser() {
        Permission expected = Permission.NOUSER;
        Permission result = authenticationService.authenticateCourse(null, "CSE1200");

        assertEquals(expected, result);
    }

    @Test
    public void authenticateCourseThrowsException() {
        String courseId = "CSE1200";
        User user = new User("email", "first name", false,
                null, null, null);
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        Permission expected = Permission.RESTRICTED;
        Permission result = authenticationService.authenticateCourse(user, courseId);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateCourseReturnsWrite() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), null, null);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        Permission expected = Permission.READ;
        Permission result = authenticationService.authenticateCourse(user, courseId);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateCourseReturnsRestricted() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(), null, null);

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));

        Permission expected = Permission.RESTRICTED;
        Permission result = authenticationService.authenticateCourse(user, courseId);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateExamReturnsNoUser() {
        Permission expected = Permission.NOUSER;
        Permission result = authenticationService.authenticateExam(null, 1);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateExamReturnsWrite() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());

        exam1.setOwner(user);

        when(examRepository.findById(exam1.getExamId())).thenReturn(Optional.of(exam1));

        Permission expected = Permission.WRITE;
        Permission result = authenticationService.authenticateExam(user, exam1.getExamId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateExamThrowsException() {
        Integer examId = 1;
        User user = new User("email", "first name", false,
                List.of(), List.of(), List.of());

        when(examRepository.findById(examId)).thenReturn(Optional.empty());

        Permission expected = Permission.RESTRICTED;
        Permission result = authenticationService.authenticateExam(user, examId);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateExamReturnsRead() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());

        User otherUser = new User("other@mail.com", "Other Name", false,
                List.of(course), List.of(), List.of());
        exam1.setOwner(otherUser);

        when(examRepository.findById(exam1.getExamId())).thenReturn(Optional.of(exam1));

        Permission expected = Permission.READ;
        Permission result = authenticationService.authenticateExam(user, exam1.getExamId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateExamReturnsRestricted() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());
        User otherUser = new User("other@mail.com", "Other Name", false,
                List.of(course), List.of(), List.of());
        exam1.setOwner(otherUser);

        when(examRepository.findById(exam1.getExamId())).thenReturn(Optional.of(exam1));

        Permission expected = Permission.RESTRICTED;
        Permission result = authenticationService.authenticateExam(user, exam1.getExamId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionReturnsNoUser() {
        Permission expected = Permission.NOUSER;
        Permission result = authenticationService.authenticateQuestion(null, 1);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionThrowsException() {
        Integer questionId = 1;
        User user = new User("email", "first name", false,
                List.of(), List.of(), List.of());

        when(questionRepository.findById(questionId)).thenReturn(Optional.empty());

        Permission expected = Permission.RESTRICTED;
        Permission result = authenticationService.authenticateQuestion(user, questionId);

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionReturnsWrite() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());

        q1.setOwner(user);

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));

        Permission expected = Permission.WRITE;
        Permission result = authenticationService.authenticateQuestion(user, q1.getQuestionId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionReturnsRestricted() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(), List.of(tag1, tag2), List.of());

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());
        User otherUser = new User("other@mail.com", "Other Name", false,
                List.of(course), List.of(), List.of());
        q1.setOwner(otherUser);

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));

        Permission expected = Permission.RESTRICTED;
        Permission result = authenticationService.authenticateQuestion(user, q1.getQuestionId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionReturnsRead() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ,  st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());
        User otherUser = new User("other@mail.com", "Other Name", false,
                List.of(course), List.of(), List.of());
        q1.setOwner(otherUser);
        q1.setExam(exam1);

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));

        Permission expected = Permission.READ;
        Permission result = authenticationService.authenticateQuestion(user, q1.getQuestionId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionReturnsWriteThroughExam() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        User user = new User("email", "first name", false,
                List.of(course), List.of(), List.of());
        User otherUser = new User("other@mail.com", "Other Name", false,
                List.of(course), List.of(), List.of());
        q1.setOwner(otherUser);
        q1.setExam(exam1);
        exam1.setOwner(user);

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));
        when(examRepository.findById(exam1.getExamId())).thenReturn(Optional.of(exam1));

        Permission expected = Permission.WRITE;
        Permission result = authenticationService.authenticateQuestion(user, q1.getQuestionId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateQuestionAdmin() {
        User user = new User("email@mail.com", "First Last", true, List.of(), List.of(), List.of());
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));

        Permission expected = Permission.WRITE;
        Permission result = authenticationService.authenticateQuestion(user, q1.getQuestionId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateExamAdmin() {
        User user = new User("email@mail.com", "First Last", true, List.of(), List.of(), List.of());
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        Permission expected = Permission.WRITE;
        Permission result = authenticationService.authenticateExam(user, exam1.getExamId());

        assertEquals(expected, result);
    }

    @Test
    public void authenticateCourseAdmin() {
        User user = new User("email@mail.com", "First Last", true, List.of(), List.of(), List.of());
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, st1, List.of(tag1));
        Exam exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE2000 Endterm", List.of(tag1, tag2));

        String courseId = "CSE1200";
        Course course = new Course(courseId, List.of(exam1), List.of(tag1, tag2), List.of(q1));

        Permission expected = Permission.WRITE;
        Permission result = authenticationService.authenticateCourse(user, course.getCourseId());

        assertEquals(expected, result);
    }

}
