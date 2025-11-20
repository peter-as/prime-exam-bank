package nl.tudelft.ewi.group19a.primeexambank.controllers;

import java.util.*;
import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.ExamService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import nl.tudelft.ewi.group19a.primeexambank.services.TestService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ExamSearchController {

    private final ExamService examService;
    private final AuthenticationService authenticationService;

    public ExamSearchController(ExamService examService, AuthenticationService authenticationService) {
        this.examService = examService;
        this.authenticationService = authenticationService;
    }

    /**
     * Retrieves and filters exams based on provided search parameters.
     *
     * @param model model for view rendering
     * @param search optional keyword search
     * @param lowerDate optional start date
     * @param upperDate optional end date
     * @param tags optional tag filters
     * @param owner optional owner filter
     * @return exams page view or error page
     */
    @GetMapping("/exams")
    public String exams(Model model,
                        @RequestParam(required = false) String search,
                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date lowerDate,
                        @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date upperDate,
                        @RequestParam(required = false) String[] tags,
                        @RequestParam(required = false) String owner) {

        // Authenticate user
        User user = (User) model.getAttribute("user");
        Permission access = authenticationService.authenticateUser(user);
        if (access == Permission.NOUSER) return "error_pages/not-logged-in";

        // Get data
        List<Exam> exams = examService.findFilteredExams(user, search, lowerDate, upperDate, tags, owner);
        Set<User> sortedAccessibleOwners = examService.getAccessibleExamOwners(user);
        Set<Tag> sortedAccessibleTags = examService.getAccessibleExamTags(user);

        // Add data to model
        model.addAttribute("exams", exams);
        model.addAttribute("owners", sortedAccessibleOwners);
        model.addAttribute("tags", sortedAccessibleTags);

        return "exams/exams";
    }

}
