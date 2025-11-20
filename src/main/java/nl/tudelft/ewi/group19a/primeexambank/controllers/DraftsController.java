package nl.tudelft.ewi.group19a.primeexambank.controllers;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DraftsController {

    private final AuthenticationService authenticationService;

    private final ExamService examService;

    private final QuestionService questionService;

    /**
     * Constructor for the Drafts Controller - Autowired with Spring
     *
     * @param authenticationService the Authentication Service
     * @param examService           the Exam Service
     * @param questionService       the Question Service
     */
    public DraftsController(AuthenticationService authenticationService, ExamService examService,
                            QuestionService questionService) {
        this.authenticationService = authenticationService;
        this.examService = examService;
        this.questionService = questionService;
    }

    /**
     * GET method to retrieve a list of My Questions, My Exams, and Shared Exams for the logged-in user
     *
     * @param model     the model object used to pass attributes to the view
     * @param search    the search term to filter exams and questions based on their contents (case-insensitive)
     * @param tags      an array of tag names to filter exams and questions based on associated tags
     *
     * @return          the name of the view page to render
     */
    @GetMapping("/drafts")
    public String drafts(Model model,
                         @RequestParam(required = false) String search,
                         @RequestParam(required = false) String[] tags) {


        User user = (User) model.getAttribute("user");

        Permission userPermission = authenticationService.authenticateUser(user);
        if (userPermission == Permission.READ || userPermission == Permission.WRITE)  {

            List<Question> questions = questionService.findMyQuestions(user, search, tags);

            List<Exam> exams = examService.findMyExams(user, search, tags);

            List<Exam> sharedExams = examService.findSharedExams(user, search, tags);
            model.addAttribute("exams", exams);
            model.addAttribute("questions", questions);
            model.addAttribute("sharedExams", sharedExams);

            // Retrieves the accessible tags for this page
            Set<Tag> accessibleTags = examService.getAccessibleTagsInDrafts(user);
            model.addAttribute("tags", accessibleTags);

            return "drafts/drafts";
        }

        return "error_pages/not-logged-in";
    }

    /**
     * POST method to create a new exam and redirect the user to its edit page
     *
     * @param model         the model object used to pass attributes to the view
     *
     * @return              the edit page of the new exam iff a user's logged in
     */
    @PostMapping("/drafts/create-exam")
    public String createNewExam(@RequestParam("examTitle") String examTitle,  Model model) {

        User user = (User) model.getAttribute("user");

        Permission userPermission = authenticationService.authenticateUser(user);
        if (userPermission == Permission.READ || userPermission == Permission.WRITE) {
            Exam exam = examService.createExamForUser(user, examTitle);
            return "redirect:/exams/" + exam.getExamId();
        }

        return "error_pages/not-logged-in";
    }

    /**
     * POST method to create a new question and redirect the user to its edit page
     *
     * @param model         the model object used to pass attributes to the view
     *
     * @return              the edit page of the new question iff a user's logged in
     */
    @PostMapping("/drafts/create-question")
    public String createNewQuestion(Model model) {

        User user = (User) model.getAttribute("user");

        Permission userPermission = authenticationService.authenticateUser(user);
        if (userPermission == Permission.READ || userPermission == Permission.WRITE) {
            Question question = questionService.createQuestionForUser(user);
            return "redirect:/questions/" + question.getQuestionId() + "/edit";
        }

        return "error_pages/not-logged-in";
    }

}