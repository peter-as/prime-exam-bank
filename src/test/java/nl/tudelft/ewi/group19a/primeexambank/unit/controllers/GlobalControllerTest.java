package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionCart;
import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.Model;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GlobalControllerTest {

    UserService userService;
    HttpSession session;
    Model model;
    User user;
    QuestionCart questionCart;

    GlobalController globalController;


    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        globalController = new GlobalController(userService);
        session = new MockHttpSession();
        model = new MockModel();
        user = new User("User@domain.nl", "First Last", false, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>());
        questionCart = Mockito.mock(QuestionCart.class);
    }

    @Test
    void modelAttributesNothingInSession() {
        globalController.modelAttributes(session, model);
        assertNull(model.getAttribute("user"));
        assertNull(model.getAttribute("questionCart"));
    }

    @Test
    void modelAttributesUserInSession() {
        model.addAttribute("user", user);
        globalController.modelAttributes(session, model);
        assertEquals(user, model.getAttribute("user"));
        assertNull(model.getAttribute("questionCart"));
    }

    @Test
    void modelAttributesQuestionCartInSession() {
        model.addAttribute("questionCart", questionCart);
        globalController.modelAttributes(session, model);
        assertNull(model.getAttribute("user"));
        assertEquals(questionCart, model.getAttribute("questionCart"));
    }

    @Test
    void modelAttributesAllInSession() {
        model.addAttribute("questionCart", questionCart);
        model.addAttribute("user", user);
        globalController.modelAttributes(session, model);
        assertEquals(user, model.getAttribute("user"));
        assertEquals(questionCart, model.getAttribute("questionCart"));
    }
}

