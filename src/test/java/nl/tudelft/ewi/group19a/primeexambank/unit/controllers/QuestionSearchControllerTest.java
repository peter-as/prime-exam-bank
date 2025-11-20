package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import nl.tudelft.ewi.group19a.primeexambank.controllers.QuestionSearchController;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class QuestionSearchControllerTest {
    QuestionService questionService;
    AuthenticationService authenticationService;
    Question question;
    User user;
    Model model;
    Date date1;
    Date date2;
    String[] tagsArr;
    Set<Tag>  tagsSet;

    QuestionSearchController questionSearchController;


    @BeforeEach
    void setUp() {
        questionService = Mockito.mock(QuestionService.class);
        authenticationService = Mockito.mock(AuthenticationService.class);
        question = new Question(LocalDateTime.now(), LocalDateTime.now(), "TextEN",
                "TextNL", "AnsEN", "AnsNL", QuestionType.MCQ,
                null, new ArrayList<>());
        Course course = new Course("CSE", new ArrayList<>(), new ArrayList<>(), List.of(question));
        user = new User("User@domain.nl", "First Last", false, List.of(course), new ArrayList<>(),
                new ArrayList<>());
        model = new MockModel();
        date1 = new Date();
        date2 = new Date();
        tagsArr = new String[] {"tag1", "tag2"};
        tagsSet = new HashSet<>();
        tagsSet.add(new Tag("tag1", "#FFFFFF"));
        tagsSet.add(new Tag("tag2", "#FFFFFF"));


        questionSearchController = new QuestionSearchController(questionService, authenticationService);
    }

    @Test
    void questionsNoUser() {
        when(authenticationService.authenticateUser(null)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", questionSearchController.questions(model, "abc",
                date1, date2, tagsArr, user.getEmail(), null, null, null, null, null));
    }

    @Test
    void questionsValid() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateUser(user)).thenReturn(Permission.READ);
        when(questionService.findFilteredQuestions(user, "abc", date1, date2, tagsArr, user.getEmail(),
                null, null, null, null, null))
                .thenReturn(List.of(question));
        when(questionService.getAccessibleQuestionOwners(user)).thenReturn(Set.of(user));
        when(questionService.getAccessibleQuestionTags(user)).thenReturn(tagsSet);
        assertEquals("questions/questions", questionSearchController.questions(model, "abc",
                date1, date2, tagsArr, user.getEmail(), null, null, null, null, null));
        assertEquals(List.of(question), model.getAttribute("questions"));
        assertEquals(Set.of(user), model.getAttribute("owners"));
        assertEquals(tagsSet, model.getAttribute("tags"));
    }
}