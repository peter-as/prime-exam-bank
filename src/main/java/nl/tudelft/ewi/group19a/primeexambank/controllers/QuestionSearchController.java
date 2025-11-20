package nl.tudelft.ewi.group19a.primeexambank.controllers;

import java.util.Date;
import java.util.List;

import java.util.*;

import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.services.*;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class QuestionSearchController {

    private final QuestionService questionService;
    private final AuthenticationService authenticationService;

    public QuestionSearchController(QuestionService questionService, AuthenticationService authenticationService) {
        this.questionService = questionService;
        this.authenticationService = authenticationService;
    }

    /**
     * Handles GET requests to filter and display questions based on search criteria.
     *
     * @param model the Spring MVC model
     * @param search optional search string for filtering
     * @param lowerDate optional start date filter
     * @param upperDate optional end date filter
     * @param tags optional tags filter
     * @param owner optional owner filter
     * @return view name for questions page or error page
     */
    @GetMapping("/questions")
    public String questions(Model model,
                            @RequestParam(required = false) String search,
                            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date lowerDate,
                            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date upperDate,
                            @RequestParam(required = false) String[] tags,
                            @RequestParam(required = false) String owner,
                            @RequestParam(required = false) Float lowerRir,
                            @RequestParam(required = false) Float upperRir,
                            @RequestParam(required = false) Float lowerDiff,
                            @RequestParam(required = false) Float upperDiff,
                            @RequestParam(required = false) String statisticsOnly) {
        // Authenticate user
        User user = (User) model.getAttribute("user");
        Permission access = authenticationService.authenticateUser(user);
        if (access == Permission.NOUSER) return "error_pages/not-logged-in";

        // Get data
        List<Question> questions = questionService.findFilteredQuestions(user, search, lowerDate, upperDate, tags, owner,
                lowerRir, upperRir, lowerDiff, upperDiff, statisticsOnly);
        Set<User> sortedAccessibleOwners = questionService.getAccessibleQuestionOwners(user);
        Set<Tag> sortedAccessibleTags = questionService.getAccessibleQuestionTags(user);

        // Add data to model
        model.addAttribute("questions", questions);
        model.addAttribute("owners", sortedAccessibleOwners);
        model.addAttribute("tags", sortedAccessibleTags);

        return "questions/questions";
    }
}
