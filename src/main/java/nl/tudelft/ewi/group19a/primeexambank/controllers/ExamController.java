package nl.tudelft.ewi.group19a.primeexambank.controllers;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.services.*;
import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import nl.tudelft.ewi.group19a.primeexambank.util.helper.FileFormatHelper;
import nl.tudelft.ewi.group19a.primeexambank.util.helper.LatexHelper;
import org.springframework.stereotype.Controller;
import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.services.ExamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import org.apache.tika.Tika;

@Controller
public class ExamController {

    private final QuestionService questionService;

    private final ExamService examService;

    private final AuthenticationService authenticationService;

    /**
     * Constructor for the Exam Controller.

     * @param questionService is an instance of the questionService class.
     * @param examService is an instance of the examService class.
     * @param authenticationService is an instance of the authenticationService class,
     *                              ensuring consistent authentication standards across all methods.
     */
    public ExamController(QuestionService questionService, ExamService examService, AuthenticationService authenticationService) {
        this.questionService = questionService;
        this.examService = examService;
        this.authenticationService = authenticationService;
    }

    /**
     * Displays the exam preview page for a given exam.

     * @param examId id of the exam.
     * @param model the model.
     * @return the exam preview page if the user has access,
     *         the "no access" page if they don't have access.
     */
    @GetMapping("/exams/{examId}")
    public String examPreview(@PathVariable Integer examId, Model model) {
        User user = (User) model.getAttribute("user");

        Permission permission = authenticationService.authenticateExam(user, examId);
        if (permission == Permission.RESTRICTED || permission == Permission.NOUSER) {
            return "error_pages/no-access";
        } else {
            try { // Should never throw because authenticator verifies the exam's existence
                Exam exam = examService.getExamById(examId);

                List<Course> courses = user.getCourses().stream().distinct()
                        .filter(course -> authenticationService
                                .authenticateCourse(user, course.getCourseId()) == Permission.WRITE)
                        .sorted(Comparator.comparing(Course::getCourseId)).collect(Collectors.toList());

                Optional<String> examCourseOptional = courses.stream().filter(c -> c.getExams().contains(exam))
                        .map(Course::getCourseId).findAny();

                String examCourse = "{Course Code}";
                if (examCourseOptional.isPresent()) examCourse = examCourseOptional.get();

                StringBuilder latexBuilder = new StringBuilder();
                latexBuilder.append("\\documentclass[a4paper,12pt]{article}\n")
                        .append("\\usepackage[margin=1in]{geometry}\n")
                        .append("\\usepackage{fancyhdr}\n")
                        .append("\\usepackage{lastpage}\n")
                        .append("\\usepackage{lipsum}\n")
                        .append("\\usepackage{graphicx}\n")
                        .append("\\usepackage{amsmath,amssymb}\n")
                        .append("\\usepackage{enumitem}\n")
                        .append("\\usepackage{array}\n")
                        .append("\\usepackage{booktabs}\n")
                        .append("\\usepackage{tikz}\n")
                        .append("\\usepackage{xcolor}\n")
                        .append("\\usepackage[hybrid]{markdown}\n")
                        .append("\\usepackage{lmodern}\n\n")

                        .append("\\definecolor{grijs}{RGB}{200,200,200}\n\n")

                        .append("\\pagestyle{fancy}\n")
                        .append("\\begin{document}\n")
                        .append("\\fancyhf{}\n")
                        .append("\\renewcommand{\\headrulewidth}{0.4pt}\n")
                        .append("\\fancyhead[L]{").append(examCourse).append("}\n")
                        .append("\\fancyhead[C]{page \\thepage\\ of \\pageref{LastPage}}\n")
                        .append("\\fancyhead[R]{\\today}\n\n")
                        .append("\\vspace*{1.5cm}\n\n")
                        .append("\\setlength{\\parindent}{0pt}\n")
                        .append("\\begin{center}\n")
                        .append("    \\LARGE \\textbf{Exam ").append(examCourse).append("} \\\\\n")
                        .append("    \\Large ").append(exam.getTitle()).append(" \\\\\n")
                        .append("    \\vspace{0.3cm}\n")
                        .append("    \\large \\today\n")
                        .append("\\end{center}\n\n")

                        .append("\\vspace*{\\stretch{1}}\n\n")
                        .append("\\begin{itemize}[leftmargin=1.5em]\n")
                        .append("    \\item Total number of pages: \\pageref{LastPage}.\n")
                        .append("    \\item This exam consists of ")
                        .append(exam.getQuestions().size())
                        .append(" questions, the weight of each subquestion is indicated on the exam.\n")
                        .append("    \\item Consulting handouts, readers, notes, books or other sources during " +
                                "this exam is prohibited. The use of electronic devices such as calculators, " +
                                "mobile phones etc is prohibited.\n")
                        .append("\\end{itemize}\n")
                        .append("\\vspace{0.5cm}\n")
                        .append("\\newpage\n\\noindent");

                Optional<Course> courseOptional = examService.getCourseOfExam(examId);
                String courseId = "";
                if (courseOptional.isPresent()) courseId = courseOptional.get().getCourseId();

                model.addAttribute("examCourse", courseId);
                model.addAttribute("currentExam", exam);
                model.addAttribute("courses", courses);
                model.addAttribute("coverPageLatex", latexBuilder.toString());
                model.addAttribute("isFavourited", user.getFavouriteExams().contains(exam));
                return "exam_preview/exam_preview";
            } catch (Exception ignored) {
                return "error_pages/no-access";
            }

        }
    }

    /**
     * POST endpoint for adding a question from cart to the exam
     *
     * @param examId - Exam to add question to
     * @param questionId - Question to duplicate and later add
     * @param model - the model
     * @return - OK if quesiton was added, 500 if something went wrong, UNAUTHORIZED if user can't write
     */
    @PostMapping("/exams/{examId}/addQuestionFromCart")
    public ResponseEntity<String> addQuestionFromCart(
            @PathVariable Integer examId, @RequestParam Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");

        Permission permission = authenticationService.authenticateExam(user, examId);
        if (permission == Permission.WRITE) {
            try {
                examService.addCartQuestionToExam(examId, questionId, user);
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
            }
            return ResponseEntity.ok("Question added to exam from cart");
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    /** TODO
     * Adds a new question to a given exam.

     * @param examId id of the exam.
     * @param model  the model.
     * @return a redirect to the current exam page.
     * @throws Exception in case exam cannot be found by the exam service.
     */
    @PostMapping("/exams/{examId}/newQuestion")
    public String newQuestion(@PathVariable Integer examId, Model model) throws Exception {
        User user = (User) model.getAttribute("user");

        Permission permissionExam = authenticationService.authenticateExam(user, examId);

        if (permissionExam == Permission.WRITE) {
            examService.addQuestionToExam(examId, user);
        }

        return "redirect:/exams/" + examId;
    }

    /** TODO - replace exam object in cart with exam title and ID
     * Enables the question cart in the browser's session and redirects the user to the question search page.
     *
     * @param examId  id of the exam the question cart is connected to and redirects to.
     * @param model   the model.
     * @param session the current session.
     * @return a redirect to the question getter in order to get all questions in the cart.
     */
    @PostMapping("/exams/{examId}/addQuestion")
    public String startQuestionCart(@PathVariable Integer examId, Model model, HttpSession session) {
        try {
            Exam examInProgress = examService.getExamById(examId);
            QuestionCart qc = (QuestionCart) session.getAttribute("questionCart");
            if (qc == null) {
                qc = new QuestionCart(examInProgress);
            } else {
                qc.setExam(examInProgress);
            }
            model.addAttribute("questionCart", qc);
            session.setAttribute("questionCart", qc);
        } catch (Exception e) {
            System.out.println(e);
        }

        return "redirect:/questions";
    }

    /**
     * Shifts question up, swapping it with the question above in the exam list.
     * If the question is the first in the list, does nothing.
     * If the user does not have READ/WRITE permissions for the exam, does nothing.
     *
     * @param examId id of the exam in question.
     * @param questionId id of the question to be swapped up.
     * @param model the model.
     * @return a response entity indicating whether the operation was successful or not
     * @throws Exception in case the exam is not found by the exam service.
     */
    @PostMapping("/exams/{examId}/questions/{questionId}/up")
    @ResponseBody
    public ResponseEntity<String> shiftQuestionUp(@PathVariable Integer examId,
                                                  @PathVariable Integer questionId, Model model) throws Exception {
        User user = (User) model.getAttribute("user");
        Exam exam = examService.getExamById(examId);
        Question question = questionService.findQuestionById(questionId);

        Permission permissionExam = authenticationService.authenticateExam(user, examId);

        if (permissionExam == Permission.WRITE) {
            List<Question> questions = exam.getQuestions();
            if (questions.contains(question)) {
                int indexQuestion = questions.indexOf(question);
                if (indexQuestion > 0) {
                    examService.swapExamQuestions(examId, indexQuestion - 1, indexQuestion);
                    return ResponseEntity.ok("Question successfully shifted up");
                }
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("The question is already at the beginning of the list");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("The question was not found");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User does not have access");
    }

    /**
     * Shifts question up, swapping it with the question below in the exam list.
     * If the question is the last in the list, does nothing.
     * If the user does not have READ/WRITE permissions for the exam, does nothing.
     *
     * @param examId id of the exam in question.
     * @param questionId id of the question to be shifted down.
     * @param model the model.
     * @return a response entity indicating whether the operation was successful or not
     * @throws Exception in case the exam is not found by the exam service.
     */
    @PostMapping("/exams/{examId}/questions/{questionId}/down")
    @ResponseBody
    public ResponseEntity<String> shiftQuestionDown(@PathVariable Integer examId,
                                                    @PathVariable Integer questionId, Model model) throws Exception {
        User user = (User) model.getAttribute("user");
        Exam exam = examService.getExamById(examId);
        Question question = questionService.findQuestionById(questionId);

        Permission permissionExam = authenticationService.authenticateExam(user, examId);

        if (permissionExam == Permission.WRITE) {
            List<Question> questions = exam.getQuestions();
            if (questions.contains(question)) {
                int indexQuestion = questions.indexOf(question);
                if (indexQuestion < questions.size() - 1) {
                    examService.swapExamQuestions(examId, indexQuestion + 1, indexQuestion);
                    return ResponseEntity.ok("Question successfully shifted down");
                }
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("The question is already at the end of the list");
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("The question was not found");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User does not have access");
    }

    /**
     * Deletes the specific question from an exam.
     * If the user has READ/WRITE access to the exam and
     * if the user has READ access to the question.
     *
     * @param examId     the id of the exam.
     * @param questionId the id of the question to delete.
     * @return a response entity indicating whether the operation was successful or not
     */
    @DeleteMapping("/exams/{examId}/questions/{questionId}")
    @ResponseBody
    public ResponseEntity<String> examDeleteQuestion(@PathVariable Integer examId,
                                                     @PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");

        Permission permissionExam = authenticationService.authenticateExam(user, examId);

        if (permissionExam == Permission.WRITE) {
            examService.deleteQuestionFromExam(examId, questionId);
            return ResponseEntity.ok("Question Successfully Removed!");
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User does not have access");
    }

    /**
     * Handles a POST request to generate LaTeX-based PDF files for a given exam.
     * This method compiles three versions of an exam:
     * The question form, the answer form and the reference answers
     * into individual PDF files using LaTeX, and returns them as strings in a Response Entity.
     *
     * @param examId the id of the exam to generate PDFs for
     * @return a hash map with all three pdf's stored by their respective key
     * @throws Exception if file system operations or LaTeX compilation throw unexpected errors
     */
    @PostMapping("/generate")
    @ResponseBody
    public ResponseEntity<Map<String, String>> generatePdf(@RequestParam Integer examId,
                                                           @RequestParam String coverPage,
                                                           @RequestParam boolean isEnglish,
                                                           @RequestParam boolean isDutch) throws Exception {

        if (!isEnglish && !isDutch) {
            isDutch = true;
            isEnglish = true;
        }

        Path dir = Files.createTempDirectory("latex-forms");

        // Adding the cover page to both the question and reference answer forms
        String questionFormLatex = coverPage;
        String referenceAnswersLatex = coverPage;

        // Calls exam service to compile all the questions in their proper Latex format (not .tex yet)
        questionFormLatex += examService.buildQuestionForm(examId, isEnglish, isDutch);
        String answerFormLatex = examService.buildAnswerForm(examId);
        referenceAnswersLatex += examService.buildReferenceAnswers(examId, isEnglish, isDutch);

        try {
            List<String> formWithImage = questionService.renderImage(dir,
                    new ArrayList<>(List.of(questionFormLatex, answerFormLatex, referenceAnswersLatex)));
            questionFormLatex = formWithImage.get(0);
            answerFormLatex = formWithImage.get(1);
            referenceAnswersLatex = formWithImage.get(2);
        } catch (Exception e) {
            System.out.println("Rendering of image unsuccessful.");
        }

        // Calls LaTeX service to compile all the strings to Latex then to pdf
        String questionFormPdf = LatexHelper
                .compileLatexToBase64Pdf(questionFormLatex, dir, "document_question");
        String answerFormPdf = LatexHelper
                .compileLatexToBase64Pdf(answerFormLatex, dir, "document_answer");
        String referenceAnswersPdf = LatexHelper
                .compileLatexToBase64Pdf(referenceAnswersLatex, dir, "document_reference");

        // If one of the latex files fails to compile to pdf (or other error)
        // Returns an internalServerError to inform the user.
        if (questionFormPdf == null || answerFormPdf == null || referenceAnswersPdf == null) {
            return ResponseEntity.internalServerError().body(Map.of("error", "PDF generation failed"));
        }

        // Creates a hash map with the appropriate data to be displayed and returned
        Map<String, String> result = new HashMap<>();

        result.put("question", questionFormPdf);
        result.put("answer", answerFormPdf);
        result.put("reference", referenceAnswersPdf);

        return ResponseEntity.ok(result);
    }

    /**
     * Updates the values of the exam.
     *
     * @param examId2 id of the exam in question.
     * @param examTitle new title of the exam.
     * @param courseCode course code of the new course of the exam.
     * @param model the model.
     * @return a response entitiy indicating whether the update was successful.
     * @throws Exception exception thrown in case exam was not found in exam service.
     */
    @PostMapping("/save")
    @ResponseBody
    public ResponseEntity<String> saveExam(
            @RequestParam("examId2") Integer examId2,
            @RequestParam("examTitle") String examTitle,
            @RequestParam(value = "courseCode", required = false) String courseCode, Model model) throws Exception {
        User user = (User) model.getAttribute("user");

        Permission permissionExam = authenticationService.authenticateExam(user, examId2);

        if (permissionExam != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User does not have access");
        }

        boolean examChangedSuccessfully = examService.saveNewExamValues(examId2, examTitle, courseCode);

        if (!examChangedSuccessfully) return ResponseEntity.internalServerError().body("Exam could not be changed");
        return ResponseEntity.ok("Exam Saved Successfully");
    }

    /**
     * Handles a post request to change the favouritisation of an exam
     *
     * @param examId the exam's id
     * @param model the model
     * @return a response entity indicating whether the update was successful.
     */
    @PostMapping("/exams/{examId}/favourite")
    public ResponseEntity<Map<String, Boolean>> examFavourite(@PathVariable Integer examId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateExam(user, examId);
        if (permission == Permission.NOUSER || permission == Permission.RESTRICTED) {
            return ResponseEntity.badRequest().build();
        }
        try {
            boolean favourited = examService.favouriteExam(examId, user);
            return ResponseEntity.ok(Map.of("favourited", favourited));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/exams/{examId}/upload")
    @ResponseBody
    public ResponseEntity<String> uploadStatistics(
            @PathVariable Integer examId, @RequestParam MultipartFile file, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permissionExam = authenticationService.authenticateExam(user, examId);

        if (permissionExam != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User does not have access");
        }

        // Detect the type of file
        Tika tika = new Tika();
        String fileType;
        try {
            fileType = tika.detect(file.getInputStream(), file.getOriginalFilename());
        } catch (IOException e) {
            return ResponseEntity.badRequest().body("File could not be read");
        }

        OperationResult<List<String[]>> fileTypeCheck;
        List<String[]> rows;
        // Tika detects csv as text/plain, so fall back to file extension
        if (fileType.equals("text/csv") || (fileType.equals("text/plain") &&
                file.getOriginalFilename().toLowerCase().endsWith(".csv"))) {
            // CSV
            fileTypeCheck = FileFormatHelper.parseCSV(file);
        } else if (fileType.equals("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")) {
            // XLSX
            fileTypeCheck = FileFormatHelper.parseXLSX(file);
        } else {
            // Invalid
            return ResponseEntity.badRequest().body("File type not supported, is the file a CSV or XLSX file?");
        }

        // Check if file is good
        if (!fileTypeCheck.isSuccess()) return ResponseEntity.badRequest().body(fileTypeCheck.getErrorMessage());

        rows = fileTypeCheck.getData();

        // Check if parsing is successful
        OperationResult<Void> result = examService.setExamStatistics(examId, rows);
        if (!result.isSuccess()) return ResponseEntity.badRequest().body(result.getErrorMessage());

        return ResponseEntity.ok("Succesfully set statistics!");
    }
}