package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.services.TagService;
import nl.tudelft.ewi.group19a.primeexambank.util.helper.LatexHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class QuestionControllerTest {

    QuestionService questionService;
    AuthenticationService authenticationService;
    TagService tagService;
    Question question;
    Question newQuestion;
    Question questionWithStats;
    User user;
    Model model;

    QuestionController questionController;


    @BeforeEach
    void setUp() {
        questionService = Mockito.mock(QuestionService.class);
        authenticationService = Mockito.mock(AuthenticationService.class);
        tagService = Mockito.mock(TagService.class);
        question = new Question(LocalDateTime.now(), LocalDateTime.now(), "TextEN",
                "TextNL", "AnsEN", "AnsNL", QuestionType.MCQ,
                null, new ArrayList<>());
        Course course = new Course("CSE", new ArrayList<>(), new ArrayList<>(), List.of(question));
        user = new User("User@domain.nl", "First Last", false, List.of(course), new ArrayList<>(),
                new ArrayList<>());
        model = new MockModel();
        newQuestion = new Question(LocalDateTime.now(), LocalDateTime.now(), "TextEN2",
                "TextNL2", "AnsEN2", "AnsNL2", QuestionType.MCQ,
                null, new ArrayList<>());
        newQuestion.setOwner(user);



        Statistics stats = new Statistics(List.of(5f, 3f), 0.4f, 0.32f);
        RelatedQuestions rq = new RelatedQuestions();
        questionWithStats = new Question(LocalDateTime.now(), LocalDateTime.now(), "TextEN3",
                "TextNL3", "AnsEN3", "AnsNL3", QuestionType.MCQ,
                stats, new ArrayList<>());
        questionWithStats.setRelatedQuestions(rq);

        questionController = new QuestionController(questionService, authenticationService, tagService);

    }

    @Test
    void questionPreviewNoUser() {
        when(authenticationService.authenticateQuestion(null, question.getQuestionId())).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", questionController.questionPreview(question.getQuestionId(), model));
    }

    @Test
    void questionPreviewNoAccess() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.RESTRICTED);
        assertEquals("error_pages/no-access", questionController.questionPreview(question.getQuestionId(), model));
    }

    @Test
    void questionPreviewNoQuestion() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(null);
        assertEquals("error_pages/no-access", questionController.questionPreview(question.getQuestionId(), model));
    }

    @Test
    void questionPreviewRead() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        assertEquals("questions/question-overview", questionController.questionPreview(question.getQuestionId(), model));
        assertEquals(question, model.getAttribute("question"));
        assertEquals(false, model.getAttribute("isOwner"));
        assertEquals(false, model.getAttribute("deletable"));
    }

    @Test
    void questionPreviewWriteInExam() {
        model.addAttribute("user", user);
        question.setExam(Mockito.mock(Exam.class));
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        assertEquals("questions/question-overview", questionController.questionPreview(question.getQuestionId(), model));
        assertEquals(question, model.getAttribute("question"));
        assertEquals(true, model.getAttribute("isOwner"));
        assertEquals(false, model.getAttribute("deletable"));
    }

    @Test
    void questionPreviewWriteNoExam() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        assertEquals("questions/question-overview", questionController.questionPreview(question.getQuestionId(), model));
        assertEquals(question, model.getAttribute("question"));
        assertEquals(true, model.getAttribute("isOwner"));
        assertEquals(true, model.getAttribute("deletable"));
    }

    @Test
    void questionEditNoUser() {
        when(authenticationService.authenticateQuestion(null, question.getQuestionId())).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", questionController.questionEdit(question.getQuestionId(), model));
    }

    @Test
    void questionEditRestricted() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.RESTRICTED);
        assertEquals("error_pages/no-access", questionController.questionEdit(question.getQuestionId(), model));
    }

    @Test
    void questionEditRead() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        assertEquals("error_pages/no-access", questionController.questionEdit(question.getQuestionId(), model));
    }

    @Test
    void questionEditNoQuestion() {
        model.addAttribute("user", user);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(null);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        assertEquals("error_pages/no-access", questionController.questionEdit(question.getQuestionId(), model));
    }

    @Test
    void questionEditValid() {
        model.addAttribute("user", user);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        assertEquals("questions/question-edit", questionController.questionEdit(question.getQuestionId(), model));
        assertEquals(question, model.getAttribute("question"));
        assertTrue(user.getCourses().containsAll((List<Course>) model.getAttribute("courses")));
    }

    @Test
    void questionEditValidMCQ() {
        model.addAttribute("user", user);
        question.setForm("A B C D");
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        assertEquals("questions/question-edit", questionController.questionEdit(question.getQuestionId(), model));
        assertEquals("A B C D", model.getAttribute("formMCQ"));
    }

    @Test
    void questionEditValidOPEN() {
        model.addAttribute("user", user);
        question.setForm("/////////////");
        question.setQuestionType(QuestionType.OPEN);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        assertEquals("questions/question-edit", questionController.questionEdit(question.getQuestionId(), model));
        assertEquals("/////////////", model.getAttribute("formOPEN"));
    }

    @Test
    void questionEditValidBOX() {
        model.addAttribute("user", user);
        question.setForm("_____________");
        question.setQuestionType(QuestionType.BOX);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        assertEquals("questions/question-edit", questionController.questionEdit(question.getQuestionId(), model));
        assertEquals("_____________", model.getAttribute("formBOX"));
    }

    @Test
    void questionEditValidLATEX() {
        model.addAttribute("user", user);
        question.setForm("There is a LaTeX text here!");
        question.setQuestionType(QuestionType.LATEX);
        when(questionService.findQuestionById(question.getQuestionId())).thenReturn(question);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        assertEquals("questions/question-edit", questionController.questionEdit(question.getQuestionId(), model));
        assertEquals("There is a LaTeX text here!", model.getAttribute("formLATEX"));
    }

    @Test
    void questionPreviewStatsWrite() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, questionWithStats.getQuestionId())).thenReturn(Permission.WRITE);
        when(questionService.findQuestionById(questionWithStats.getQuestionId())).thenReturn(questionWithStats);

        assertEquals("questions/question-stats",
                questionController.questionPreviewStats(questionWithStats.getQuestionId(), model));
    }

    @Test
    void questionPreviewStatsRead() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, questionWithStats.getQuestionId())).thenReturn(Permission.READ);
        when(questionService.findQuestionById(questionWithStats.getQuestionId())).thenReturn(questionWithStats);

        assertEquals("questions/question-stats",
                questionController.questionPreviewStats(questionWithStats.getQuestionId(), model));
    }

    @Test
    void questionPreviewStatsNoAccess() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.RESTRICTED);
        assertEquals("error_pages/no-access", questionController.questionPreviewStats(question.getQuestionId(), model));
    }

    @Test
    void questionPreviewStatsNoUser() {
        when(authenticationService.authenticateQuestion(null, question.getQuestionId())).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", questionController.questionPreviewStats(question.getQuestionId(), model));
    }

    @Test
    void unknownRequest() {
        assertEquals("error_pages/no-access", questionController.unknownRequest());
    }

    @Test
    void questionSaveNoUser() {
        when(authenticationService.authenticateQuestion(null, 1)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in",
                questionController.questionSave(1, question, List.of("CSE"), null,
                        "", "", "", "", model));
    }

    @Test
    void questionSaveNoAccess() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.RESTRICTED);
        assertEquals("error_pages/no-access",
                questionController.questionSave(1, question, List.of("CSE"), null,
                        "", "", "", "", model));
    }

    @Test
    void questionSaveRead() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        assertEquals("error_pages/no-access",
                questionController.questionSave(1, question, List.of("CSE"), null,
                        "", "", "", "", model));
    }

    @Test
    void questionSaveUpdateFail() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        when(questionService.updateQuestion(question, 1, List.of("CSE"), List.of(),
                List.of("", "", "", ""))).thenThrow(new RuntimeException());
        assertEquals("error_pages/no-access",
                questionController.questionSave(1, question, List.of("CSE"), null,
                        "", "", "", "", model));
    }

    @Test
    void questionSaveValid() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, 1)).thenReturn(Permission.WRITE);
        when(questionService.updateQuestion(question, 1, List.of("CSE"), List.of(),
                List.of("", "", "", ""))).thenReturn(newQuestion);
        assertEquals("redirect:/questions/0",
                questionController.questionSave(1, question, List.of("CSE"), null,
                        "", "", "", "", model));
    }

    @Test
    void questionDuplicateNoUser() {
        when(authenticationService.authenticateQuestion(null, question.getQuestionId())).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", questionController.questionDuplicate(question.getQuestionId(), model));
    }

    @Test
    void questionDuplicateRestricted() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.RESTRICTED);
        assertEquals("error_pages/no-access", questionController.questionDuplicate(question.getQuestionId(), model));
    }

    @Test
    void questionDuplicateNoQuestion() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        when(questionService.duplicateQuestion(question.getQuestionId(), user)).thenThrow(new RuntimeException("abc"));
        assertEquals("error_pages/no-access", questionController.questionDuplicate(question.getQuestionId(), model));
    }

    @Test
    void questionDuplicateValid() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        when(questionService.duplicateQuestion(question.getQuestionId(), user)).thenReturn(newQuestion);
        assertEquals("redirect:/questions/0/edit", questionController.questionDuplicate(question.getQuestionId(), model));
    }

    @Test
    void questionDeleteNoUser() {
        when(authenticationService.authenticateQuestion(null, question.getQuestionId())).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", questionController.questionDelete(question.getQuestionId(), model));
    }

    @Test
    void questionDeleteNoAccess() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.RESTRICTED);
        assertEquals("error_pages/no-access", questionController.questionDelete(question.getQuestionId(), model));
    }

    @Test
    void questionDeleteRead() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.READ);
        assertEquals("error_pages/no-access", questionController.questionDelete(question.getQuestionId(), model));
    }

    @Test
    void questionDeleteFailDelete() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        when(questionService.deleteQuestion(question.getQuestionId())).thenReturn(false);
        assertEquals("error_pages/no-access", questionController.questionDelete(question.getQuestionId(), model));
    }

    @Test
    void questionDeleteValid() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, question.getQuestionId())).thenReturn(Permission.WRITE);
        when(questionService.deleteQuestion(question.getQuestionId())).thenReturn(true);
        assertEquals("redirect:/questions", questionController.questionDelete(question.getQuestionId(), model));
    }

    @Test
    void generateFail() {
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.createTempDirectory(any())).thenThrow(new IOException());
            ResponseEntity<String> response = questionController.generatePdf("latex");
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("Error generating PDF: null", response.getBody());
        }
    }

    @Test
    void generatePdfTest() throws IOException {
        String latex = "This is a nice day";

        List<String> processedLatex = List.of(latex);
        when(questionService.renderImage(any(), eq(List.of(latex)))).thenReturn(processedLatex);
        try (MockedStatic<LatexHelper> mockedStatic = mockStatic(LatexHelper.class)) {
            mockedStatic.when(() -> LatexHelper.compileLatexToBase64Pdf(anyString(),
                    any(Path.class), eq("preview"))).thenReturn("Base64Pdf");

            assertEquals(ResponseEntity.ok("Base64Pdf"), questionController.generatePdf(latex));
        }
    }

    @Test
    void generatePDFTestFail() throws IOException {
        String latex = "This is a nice day";

        List<String> processedLatex = List.of(latex);
        when(questionService.renderImage(any(), eq(List.of(latex)))).thenReturn(processedLatex);
        try (MockedStatic<LatexHelper> mockedStatic = mockStatic(LatexHelper.class)) {
            mockedStatic.when(() -> LatexHelper.compileLatexToBase64Pdf(anyString(),
                    any(Path.class), eq("preview"))).thenReturn(null);
            ResponseEntity<String> re = questionController.generatePdf(latex);
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, re.getStatusCode());
            assertEquals("PDF generation failed", re.getBody());
        }
    }

    @Test
    void generatePDFExceptionCaught() throws IOException {
        when(questionService.renderImage(any(Path.class), anyList())).thenThrow(new IOException());
        ResponseEntity<String> re = questionController.generatePdf("This is a nice day");
        assertEquals(HttpStatus.OK, re.getStatusCode());
    }

    @Test
    void imageUploadSuccess() throws IOException {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        when(file.getOriginalFilename()).thenReturn("test_image.png");
        when(questionService.uploadImage(anyInt(), any(MultipartFile.class))).thenReturn("image/folder/1");
        assertEquals("image/folder/1", questionController.handleImageUpload(1, file).getBody());
    }

    @Test
    void emptyFile() throws IOException {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        when(questionService.uploadImage(anyInt(), any(MultipartFile.class))).thenThrow(new IOException());
        ResponseEntity<String> re = questionController.handleImageUpload(1, file);
        assertEquals(HttpStatus.BAD_REQUEST, re.getStatusCode());
        assertEquals("Image upload was unsuccessful", re.getBody());
    }

    @Test
    void noAccessFavourite() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, 1)).thenReturn(Permission.NOUSER);
        assertEquals(HttpStatus.BAD_REQUEST, questionController.questionFavourite(1, model).getStatusCode());
        when(authenticationService.authenticateQuestion(user, 1)).thenReturn(Permission.RESTRICTED);
        assertEquals(HttpStatus.BAD_REQUEST, questionController.questionFavourite(1, model).getStatusCode());
    }

    @Test
    void favouriteSuccess() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, 1)).thenReturn(Permission.READ);
        when(questionService.favouriteQuestion(1, user)).thenReturn(true);
        ResponseEntity<Map<String, Boolean>> response = questionController.questionFavourite(1, model);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("favourited", true), response.getBody());
    }

    @Test
    void favouriteExceptionCatch() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateQuestion(user, 1)).thenReturn(Permission.READ);
        when(questionService.favouriteQuestion(1, user)).thenThrow(new Exception());
        ResponseEntity<Map<String, Boolean>> response = questionController.questionFavourite(1, model);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
