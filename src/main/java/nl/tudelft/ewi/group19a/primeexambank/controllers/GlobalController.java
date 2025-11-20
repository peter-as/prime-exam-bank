package nl.tudelft.ewi.group19a.primeexambank.controllers;

import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionCart;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalController {

    UserService userService;

    public GlobalController(UserService userService) {
        this.userService = userService;
    }

    @ModelAttribute
    public void modelAttributes(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            try {
                user = userService.getUserById(user.getEmail());
            } catch (Exception e) {
                user = null;
            }
            model.addAttribute("user", user);
        }

        QuestionCart qc = (QuestionCart) session.getAttribute("questionCart");
        if (qc != null) {
            model.addAttribute("questionCart", qc);
        }

    }
}
