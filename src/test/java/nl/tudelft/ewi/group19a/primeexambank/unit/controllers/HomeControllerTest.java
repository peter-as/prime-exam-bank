package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import org.mockito.Mockito;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HomeControllerTest {

    HomeController homeController;
    UserService userService;
    Model model;

    @BeforeEach
    public void setup() {
        userService = Mockito.mock(UserService.class);
        model = new MockModel();
        homeController = new HomeController(userService);
    }

    @Test
    void homeMain() {
        assertEquals("home/home", homeController.homeMain(model));
    }
}