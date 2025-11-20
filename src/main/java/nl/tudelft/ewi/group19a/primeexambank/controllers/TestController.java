package nl.tudelft.ewi.group19a.primeexambank.controllers;

import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.ExamService;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.services.TestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


/**
 * WARNING: This controller is for testing purposes only!
 * This controller does not follow proper code design principles and contains
 * hardcoded values and direct repository access. It is used solely for development
 * and testing of database functionality.
 * TODO: Remove this entire controller at end of project
 */
@Controller
public class TestController {

    private final TestService testService;
    private final QuestionService questionService;
    private final ExamService examService;
    private final QuestionRepository questionRepository;

    public TestController(TestService testService,
                          QuestionService questionService,
                          ExamService examService, QuestionRepository questionRepository) {
        this.testService = testService;
        this.questionService = questionService;
        this.examService = examService;
        this.questionRepository = questionRepository;
    }

    /**
     * Creates test data in the database.
     * WARNING: For testing purposes only!
     * This will delete any data that currently exists in the database!
     *
     */
    @GetMapping("/testData")
    public String createTestDataSQL(Model model) {
        testService.createTestDataSQL();
        return "redirect:/exams";
    }

}
