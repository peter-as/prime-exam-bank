package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.ExamService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class DraftsControllerTest {
    AuthenticationService authenticationService;
    ExamService examService;
    QuestionService questionService;
    Model model;
    Exam exam1;
    Exam exam2;
    Question question1;
    User user;

    DraftsController draftsController;

    Tag tag;



    @BeforeEach
    void setUp() {
        authenticationService = Mockito.mock(AuthenticationService.class);
        examService = Mockito.mock(ExamService.class);
        questionService = Mockito.mock(QuestionService.class);
        model = new MockModel();
        user = new User("User@domain.nl", "First Last", false, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam1", new ArrayList<>());
        exam2 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam2", new ArrayList<>());
        question1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "TextEN",
                "TextNL", "AnsEN", "AnsNL", QuestionType.MCQ,
                null, new ArrayList<>());

        tag = new Tag("tag name", "fac4ed");

        draftsController = new DraftsController(authenticationService, examService, questionService);
    }

    @Test
    void draftsMainNoUser() {
        when(authenticationService.authenticateUser(null)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", draftsController.drafts(model, "abc", null));
    }

    @Test
    void draftsMainValid() {
        model.addAttribute("user", user);

        when(authenticationService.authenticateUser(user)).thenReturn(Permission.READ);
        when(questionService.findMyQuestions(eq(user), any(String.class), any(String[].class))).thenReturn(List.of(question1));
        when(examService.findMyExams(eq(user), any(String.class), any(String[].class))).thenReturn(List.of(exam1));
        when(examService.findSharedExams(eq(user), any(String.class), any(String[].class))).thenReturn(List.of(exam2));
        when(examService.getAccessibleTagsInDrafts(user)).thenReturn(Set.of(tag));
        assertEquals("drafts/drafts", draftsController.drafts(model, "abc", new String[] {}));
        assertEquals(List.of(exam1), model.getAttribute("exams"));
        assertEquals(List.of(exam2), model.getAttribute("sharedExams"));
        assertEquals(List.of(question1), model.getAttribute("questions"));
    }

    @Test
    void createNewExamNoUser() {
        when(authenticationService.authenticateUser(null)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", draftsController.createNewExam("exam title", model));
    }

    @Test
    void createNewExamValid() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateUser(user)).thenReturn(Permission.READ);
        when(examService.createExamForUser(user, "Exam1")).thenReturn(exam1);
        assertEquals("redirect:/exams/0", draftsController.createNewExam("Exam1", model));
    }

    @Test
    void createNewQuestionNoUser() {
        when(authenticationService.authenticateUser(null)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", draftsController.createNewQuestion(model));
    }

    @Test
    void createNewQuestionValid() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateUser(user)).thenReturn(Permission.READ);
        when(questionService.createQuestionForUser(user)).thenReturn(question1);
        assertEquals("redirect:/questions/0/edit", draftsController.createNewQuestion(model));
    }



}
