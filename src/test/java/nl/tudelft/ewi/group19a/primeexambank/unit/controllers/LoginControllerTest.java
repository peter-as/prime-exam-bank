package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpSession;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class LoginControllerTest {

    UserService userService;
    HttpSession session;
    User user;

    LoginController loginController;


    @BeforeEach
    void setUp() {
        userService = Mockito.mock(UserService.class);
        session = new MockHttpSession();
        user = new User("User@domain.nl", "First Last", false, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>());

        loginController = new LoginController(userService);
    }

    @Test
    void loginInvalidUser() throws Exception {
        when(userService.getUserById("incorrect@domain.nl")).thenThrow(new IllegalArgumentException("Incorrect user"));
        assertEquals("login/login", loginController.login("incorrect@domain.nl", session));
        assertNull(session.getAttribute("user"));
    }

    @Test
    void loginValidUser() throws Exception {
        when(userService.getUserById(user.getEmail())).thenReturn(user);
        assertEquals("redirect:/", loginController.login(user.getEmail(), session));
        assertEquals(user, session.getAttribute("user"));
    }

    @Test
    void showLoginForm() {
        assertEquals("login/login", loginController.showLoginForm());
    }
}