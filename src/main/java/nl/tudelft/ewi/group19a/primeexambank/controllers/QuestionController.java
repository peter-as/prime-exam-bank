package nl.tudelft.ewi.group19a.primeexambank.controllers;


import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.util.helper.LatexHelper;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.services.TagService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/questions")
public class QuestionController {

    private final QuestionService questionService;
    private final AuthenticationService authenticationService;
    private final TagService tagService;

    /**
     * Constructor for the Question Controller - Autowired with Spring
     *
     * @param authenticationService the Authentication Service
     * @param questionService       the Question Service
     */
    public QuestionController(QuestionService questionService,
                              AuthenticationService authenticationService,
                              TagService tagService) {
        this.questionService = questionService;
        this.authenticationService = authenticationService;
        this.tagService = tagService;
    }

    @GetMapping("/{questionId}")
    public String questionPreview(@PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);

        if (permission == Permission.NOUSER) return "error_pages/not-logged-in";
        if (permission == Permission.RESTRICTED) return "error_pages/no-access";

        Question question = questionService.findQuestionById(questionId);
        if (question == null) return "error_pages/no-access";
        try {
            questionService.deleteUnusedImages(questionId,
                    new ArrayList<>(List.of(question.getDescriptionEN(), question.getAnswerEN(),
                            question.getDescriptionNL(), question.getAnswerNL(), question.getForm())));
        } catch (Exception e) {
            System.out.println("Image deletion failed");
        }
        model.addAttribute("question", question);
        boolean isOwner = permission == Permission.WRITE;
        model.addAttribute("isOwner", isOwner);
        model.addAttribute("deletable", isOwner && question.getExam() == null);
        model.addAttribute("formMCQ", "");
        model.addAttribute("formOPEN", "");
        model.addAttribute("formBOX", "");
        model.addAttribute("formLATEX", "");
        model.addAttribute("isFavourited", user.getFavouriteQuestions().contains(question));
        return "questions/question-overview";
    }

    /**
     * GET method for question edit, gets the specific question
     *
     * @param questionId the id of the question
     * @param model the model object to pass attributes
     * @return the name of the page to render
     */
    //TODO: Question type, tags
    @GetMapping("/{questionId}/edit")
    public String questionEdit(@PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);

        if (permission == Permission.NOUSER) {
            return "error_pages/not-logged-in";
        }

        if (permission != Permission.WRITE) {
            return "error_pages/no-access";
        }

        Question question = questionService.findQuestionById(questionId);
        if (question == null) return "error_pages/no-access";

        List<Tag> allTags = tagService.getQuestionTagsFromUser(user);
        if (allTags == null) return "error_pages/no-access";

        model.addAttribute("formMCQ", "Enter LaTeX or change size to generate a form!");
        model.addAttribute("formOPEN", "Enter LaTeX or change size to generate a form!");
        model.addAttribute("formBOX", "Enter LaTeX or change size to generate a form!");
        model.addAttribute("formLATEX", "Enter LaTeX!");

        switch (question.getQuestionType()) {
            case MCQ ->  model.addAttribute("formMCQ", question.getForm());
            case OPEN ->  model.addAttribute("formOPEN", question.getForm());
            case BOX -> model.addAttribute("formBOX", question.getForm());
            default -> model.addAttribute("formLATEX", question.getForm());
        }

        model.addAttribute("question", question);
        List<UserCoursePermission> userCourse = user.getCoursePermissions();

        model.addAttribute("courses", userCourse.stream().filter(p -> p.getPermission() == Permission.WRITE)
                .map(UserCoursePermission::getCourse).distinct()
                .sorted(Comparator.comparing(Course::getCourseId)).collect(Collectors.toList()));
        model.addAttribute("tags", allTags);
        model.addAttribute("questionTags", question.getTags().stream().map(Tag::getName).toList());
        return "questions/question-edit";
    }

    @GetMapping("/{questionId}/stats")
    public String questionPreviewStats(@PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);
        if (permission == Permission.NOUSER) return "error_pages/not-logged-in";
        if (permission == Permission.RESTRICTED) return "error_pages/no-access";

        Question question = questionService.findQuestionById(questionId);
        if (question == null) return "error_pages/no-access";

        List<Question> relatedMinusSelf = new ArrayList<>(List.copyOf(question.getRelatedQuestions().getQuestionGroup()));
        relatedMinusSelf.remove(question);

        model.addAttribute("mainQuestion", question);
        model.addAttribute("relatedQuestions", relatedMinusSelf);
        return "questions/question-stats";
    }

    @GetMapping("/**")
    public String unknownRequest() {
        return "error_pages/no-access";
    }

    /**
     * Post method for updating a question
     *
     * @param questionId the id of the question
     * @param question the question with the new data
     * @param selectedCourses the list of selected courses to assign the question to
     * @param submittedTags the tags in the tag bar
     * @param formMCQ the text entered in the MCQ field
     * @param formOPEN the text entered in the OPEN field
     * @param formBOX the text entered in the BOX field
     * @param formLATEX the text entered in the LATEX field
     * @param model the model object to pass attributes
     * @return the name of the page to render
     */
    //TODO: Add tags
    @PostMapping("{questionId}")
    public String questionSave(@PathVariable Integer questionId, @ModelAttribute("question") Question question,
                               @RequestParam(value = "selectedCourses", required = false) List<String> selectedCourses,
                               @RequestParam(value = "submittedTags", required = false) Set<String> submittedTags,
                               @RequestParam(value = "formMCQ") String formMCQ,
                               @RequestParam(value = "formOPEN") String formOPEN,
                               @RequestParam(value = "formBOX") String formBOX,
                               @RequestParam(value = "formLATEX") String formLATEX,
                               Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);
        if (permission == Permission.NOUSER) {
            return "error_pages/not-logged-in";
        }
        if (permission != Permission.WRITE) {
            return "error_pages/no-access";
        }
        if (selectedCourses == null) selectedCourses = new ArrayList<>();
        if (submittedTags == null) submittedTags = new HashSet<>();
        List<String> tags = new ArrayList<>(submittedTags);

        Question questionNew;
        try {
            questionNew = questionService.updateQuestion(question, questionId, selectedCourses, tags,
                    new ArrayList<>(List.of(formMCQ, formOPEN, formBOX, formLATEX)));
        } catch (Exception e) {
            return "error_pages/no-access";
        }
        return "redirect:/questions/" + questionNew.getQuestionId();
    }

    /**
     * POST method for duplicating a question
     *
     * @param questionId the id of the question
     * @param model the model object to pass attributes
     * @return the name of the page to render
     */
    //TODO: fix the course being duplicated under the user's courses (currently patched up)
    @PostMapping("/{questionId}/duplicate")
    public String questionDuplicate(@PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);
        if (permission == Permission.NOUSER) {
            return "error_pages/not-logged-in";
        }
        if (permission == Permission.RESTRICTED) {
            return "error_pages/no-access";
        }

        Question question;
        try {
            question = questionService.duplicateQuestion(questionId, user);
        } catch (Exception e) {
            return "error_pages/no-access";
        }
        return "redirect:/questions/" + question.getQuestionId() + "/edit";
    }

    /**
     * POST method for deleting a question
     *
     * @param questionId the id of the question
     * @param model the model object to pass attributes
     * @return the name of the page to render
     */
    @PostMapping("/{questionId}/delete")
    public String questionDelete(@PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);
        if (permission == Permission.NOUSER) {
            return "error_pages/not-logged-in";
        }
        if (permission != Permission.WRITE) {
            return "error_pages/no-access";
        }

        if (questionService.deleteQuestion(questionId)) return "redirect:/questions";
        return "error_pages/no-access";
    }

    /**
     * Handles a POST request to generate LaTeX-based PDF files for a question.
     * This method compiles the input into a individual PDF file using LaTeX,
     * and returns them as strings in a Response Entity.
     *
     * @param latex the LaTeX to be rendered
     * @return the pdf
     */
    @PostMapping("/generate")
    @ResponseBody
    public ResponseEntity<String> generatePdf(@RequestBody(required = false) String latex) {
        if (latex == null) {
            latex = "";
        }
        try {

            // Takes the images and places them in a temporary directory so it can render them
            Path tempDir = Files.createTempDirectory("latex-preview");
            try {
                latex = questionService.renderImage(tempDir, new ArrayList<>(List.of(latex))).get(0);
            } catch (Exception e) {
                System.out.println("Rendering of image unsuccessful.");
            }

            // Normal rendering
            String text = "\\documentclass{article}\n" +
                    "\\usepackage{graphicx}\n" +
                    "\\usepackage[hybrid]{markdown}\n" +
                    "\\usepackage{tikz}\n" +
                    "\\usepackage{xcolor}\n" +
                    "\\definecolor{grijs}{RGB}{200,200,200}\n" +
                    "\\pagestyle{empty}\n" +
                    "\\setlength{\\parindent}{0pt}\n" +
                    "\\begin{document}\n" +
                    "\\vspace*{0.1cm}\n" +
                    latex + "\n" +
                    "\\end{document}";
            String base64Pdf = LatexHelper.compileLatexToBase64Pdf(text, tempDir, "preview");

            if (base64Pdf == null) {
                return ResponseEntity.internalServerError().body("PDF generation failed");
            }

            return ResponseEntity.ok(base64Pdf);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error generating PDF: " + e.getMessage());
        }
    }

    /**
     * Uploads an image into the files
     *
     * @param id the question's id to which the image should belong to
     * @param file the file itself
     *
     * @return a relative path to the file
     */
    @PostMapping("/{id}/uploadImage")
    @ResponseBody
    public ResponseEntity<String> handleImageUpload(@PathVariable Integer id,
                                                    @RequestParam("image") MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            if (filename == null || !filename.matches("(?i).+\\.(png|jpg|jpeg|gif|bmp|webp)$")) {
                throw new Exception("Invalid file extension.");
            }
            return ResponseEntity.ok(questionService.uploadImage(id, file));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Image upload was unsuccessful");
        }
    }

    /**
     * Handles a post request to change the favouritisation of a question
     *
     * @param questionId the question's id
     * @param model the model
     * @return a response entity indicating whether the update was successful.
     */
    @PostMapping("{questionId}/favourite")
    public ResponseEntity<Map<String, Boolean>> questionFavourite(@PathVariable Integer questionId, Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateQuestion(user, questionId);
        if (permission == Permission.NOUSER || permission == Permission.RESTRICTED) {
            return ResponseEntity.badRequest().build();
        }
        try {
            boolean favourited = questionService.favouriteQuestion(questionId, user);
            return ResponseEntity.ok(Map.of("favourited", favourited));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}