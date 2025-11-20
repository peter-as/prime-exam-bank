package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.ExamService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ExamSearchControllerTest {

    ExamService examService;
    AuthenticationService authenticationService;
    Model model;
    User user;
    Exam exam;

    ExamSearchController examSearchController;

    @BeforeEach
    void setUp() {
        examService = Mockito.mock(ExamService.class);
        authenticationService = Mockito.mock(AuthenticationService.class);
        model = new MockModel();
        user = new User("User@domain.nl", "First Last", false, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>());
        exam = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam1", new ArrayList<>());

        examSearchController = new ExamSearchController(examService, authenticationService);
    }

    @Test
    void examsNoUser() {
        when(authenticationService.authenticateUser(null)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in",
                examSearchController.exams(model, "abc", new Date(), new Date(),
                        new String[]{"tag1"}, "Owner"));
    }

    @Test
    void examsValid() {
        Date date = new Date();
        model.addAttribute("user", user);
        when(authenticationService.authenticateUser(user)).thenReturn(Permission.READ);
        when(examService.findFilteredExams(user, "abc", date, date, new String[]{"tag1"}, "Owner"))
                .thenReturn(List.of(exam));
        when(examService.getAccessibleExamOwners(user)).thenReturn(Set.of(user));
        when(examService.getAccessibleExamTags(user)).thenReturn(Set.of(new Tag("tag1", "#FFFFFF")));

        assertEquals("exams/exams",
                examSearchController.exams(model, "abc", date, date,
                        new String[]{"tag1"}, "Owner"));

        assertEquals(model.getAttribute("exams"), List.of(exam));
        assertEquals(model.getAttribute("tags"), Set.of(new Tag("tag1", "#FFFFFF")));
        assertEquals(model.getAttribute("owners"), Set.of(user));
    }

}