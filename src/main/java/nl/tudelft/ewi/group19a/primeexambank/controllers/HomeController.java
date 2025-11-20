package nl.tudelft.ewi.group19a.primeexambank.controllers;

import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping({"/", "/home"})
    public String homeMain(Model model) {
        User user = (User) model.getAttribute("user");
        if (user == null) return "home/home";
        model.addAttribute("recentEdits", userService.getRecentEdits(user));
        model.addAttribute("favouriteQuestions", user.getFavouriteQuestions());
        model.addAttribute("favouriteExams", user.getFavouriteExams());
        return "home/home";
    }

}
