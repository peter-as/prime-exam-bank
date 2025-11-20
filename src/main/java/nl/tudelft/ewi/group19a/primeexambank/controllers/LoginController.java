package nl.tudelft.ewi.group19a.primeexambank.controllers;

import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public String login(@RequestParam(required = false) String email, HttpSession session) {
        logger.debug("Logging in user with email: " + email);
        User user = null;
        try {
            user = userService.getUserById(email);
        } catch (Exception e) {
            System.out.println(e);
            return "login/login";
        }
        session.removeAttribute("questionCart");
        session.setAttribute("user", user);
        return "redirect:/";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login/login";
    }
}