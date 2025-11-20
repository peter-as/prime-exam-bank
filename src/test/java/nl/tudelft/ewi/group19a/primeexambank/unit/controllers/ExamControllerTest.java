package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import jakarta.servlet.http.HttpSession;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.services.*;
import nl.tudelft.ewi.group19a.primeexambank.controllers.*;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import nl.tudelft.ewi.group19a.primeexambank.util.helper.FileFormatHelper;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ExamControllerTest {


    ExamService examService;
    QuestionService questionService;
    AuthenticationService authenticationService;
    Model model;
    HttpSession session;
    User user;
    Exam exam;
    Question questionId1;
    Question questionId2;
    ExamController examController;

    @BeforeEach
    void setUp() {
        examService = Mockito.mock(ExamService.class);
        authenticationService = Mockito.mock(AuthenticationService.class);
        model = new MockModel();
        session = new MockHttpSession();
        user = new User("User@domain.nl", "First Last", false, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>());
        exam = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam1", new ArrayList<>());

        // Adding 2 questions to exam
        questionId1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "id=1", "",
                "", "", QuestionType.OPEN,
                null, new ArrayList<>());
        questionId1.setExam(exam);

        questionId2 = new Question(LocalDateTime.now(), LocalDateTime.now(), "id=2", "",
                "", "", QuestionType.MCQ,
                null, new ArrayList<>());
        questionId2.setExam(exam);

        questionService = Mockito.mock(QuestionService.class);

        examController = new ExamController(questionService, examService, authenticationService);
    }

    @Test
    void examPreviewNoUser() {
        when(authenticationService.authenticateExam(eq(null), any(Integer.class))).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/no-access", examController.examPreview(1, model));
    }

    @Test
    void examPreviewNoExam() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        when(examService.getExamById(1)).thenThrow(new RuntimeException());
        assertEquals("error_pages/no-access", examController.examPreview(1, model));
    }

    @Test
    void examPreviewValid() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        when(examService.getExamById(1)).thenReturn(exam);
        assertEquals("exam_preview/exam_preview", examController.examPreview(1, model));
        assertEquals(exam, model.getAttribute("currentExam"));
    }

    @Test
    void examAddQuestionTest() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("redirect:/exams/1", examController.newQuestion(1, model));
        verify(examService).addQuestionToExam(1, user);
    }

    @Test
    void examAddQuestionTestNoPermission() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);

        assertEquals("redirect:/exams/1", examController.newQuestion(1, model));
        verify(examService, never()).addQuestionToExam(1, user);
    }

    @Test
    void examDeleteQuestion() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);
        assertEquals("Question Successfully Removed!",
                examController.examDeleteQuestion(1, 2, model).getBody());

        verify(examService).deleteQuestionFromExam(1, 2);
    }

    @Test
    void examDeleteQuestionNoPermission() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        assertEquals("User does not have access",
                examController.examDeleteQuestion(1, 2, model).getBody());
        verifyNoInteractions(examService);
    }

    @Test
    void examShiftQuestionUpTestValidSwap() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(2)).thenReturn(mockQuestion2);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("Question successfully shifted up",
                examController.shiftQuestionUp(1, 2, model).getBody());
        verify(examService).swapExamQuestions(1, 0, 1);
    }

    @Test
    void examShiftQuestionUpTestNoAccess() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(2)).thenReturn(mockQuestion2);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);

        assertEquals("User does not have access",
                examController.shiftQuestionUp(1, 2, model).getBody());
        verify(examService, never()).swapExamQuestions(anyInt(), anyInt(), anyInt());
    }

    @Test
    void examShiftQuestionUpTestNoQuestionAbove() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(1)).thenReturn(mockQuestion1);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("The question is already at the beginning of the list",
                examController.shiftQuestionUp(1, 1, model).getBody());
        verify(examService, never()).swapExamQuestions(anyInt(), anyInt(), anyInt());
    }

    @Test
    void examShiftQuestionUpTestQuestionNotInExam() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        Question mockQuestion3 = mock(Question.class);
        when(mockQuestion3.getQuestionId()).thenReturn(3);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(3)).thenReturn(mockQuestion3);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("The question was not found",
                examController.shiftQuestionUp(1, 3, model).getBody());
        verify(examService, never()).swapExamQuestions(anyInt(), anyInt(), anyInt());
    }

    @Test
    void examShiftQuestionDownTestValidSwap() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(1)).thenReturn(mockQuestion1);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("Question successfully shifted down",
                examController.shiftQuestionDown(1, 1, model).getBody());
        verify(examService).swapExamQuestions(1, 1, 0);
    }

    @Test
    void examShiftQuestionDownTestNoAccess() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(1)).thenReturn(mockQuestion1);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);

        assertEquals("User does not have access",
                examController.shiftQuestionDown(1, 1, model).getBody());
        verify(examService, never()).swapExamQuestions(anyInt(), anyInt(), anyInt());
    }

    @Test
    void examShiftQuestionDownTestNoQuestionBelow() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(2)).thenReturn(mockQuestion2);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("The question is already at the end of the list",
                examController.shiftQuestionDown(1, 2, model).getBody());
        verify(examService, never()).swapExamQuestions(anyInt(), anyInt(), anyInt());
    }

    @Test
    void examShiftQuestionDownTestQuestionNotInExam() throws Exception {
        Exam mockExam = mock(Exam.class);

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);

        Question mockQuestion3 = mock(Question.class);
        when(mockQuestion3.getQuestionId()).thenReturn(3);

        when(mockExam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2));

        model.addAttribute("user", user);
        when(examService.getExamById(1)).thenReturn(mockExam);
        when(questionService.findQuestionById(3)).thenReturn(mockQuestion3);

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        assertEquals("The question was not found",
                examController.shiftQuestionDown(1, 3, model).getBody());
        verify(examService, never()).swapExamQuestions(anyInt(), anyInt(), anyInt());
    }

    @Test
    void generateLatexPdfTestCorrect() throws Exception {
        when(examService.buildQuestionForm(1, true, true))
                .thenReturn("\\begin{document}\nexampleLatexQ\n\\end{document}");
        when(examService.buildAnswerForm(1))
                .thenReturn("\\begin{document}\nexampleLatexA\n\\end{document}");
        when(examService.buildReferenceAnswers(1, true, true))
                .thenReturn("\\begin{document}\nexampleLatexR\n\\end{document}");
        List<String> forms = new ArrayList<>(List.of("\\begin{document}\nexampleLatexQ\n\\end{document}",
                "\\begin{document}\nexampleLatexA\n\\end{document}",
                "\\begin{document}\nexampleLatexR\n\\end{document}"));
        when(questionService.renderImage(any(Path.class), anyList())).thenReturn(forms);

        ResponseEntity<Map<String, String>> response =
                examController.generatePdf(1, "Cover", true, true);

        // assertEquals(3, response.getBody().keySet());
        assertEquals(3, response.getBody().size());
    }

    @Test
    void generateLatexPdfTestXor() throws Exception {
        when(examService.buildQuestionForm(1, true, true))
                .thenReturn("\\begin{document}\nexampleLatexQ\n\\end{document}");
        when(examService.buildAnswerForm(1))
                .thenReturn("\\begin{document}\nexampleLatexA\n\\end{document}");
        when(examService.buildReferenceAnswers(1, true, true))
                .thenReturn("\\begin{document}\nexampleLatexR\n\\end{document}");

        Path path = Files.createTempDirectory("latex-forms");

        ResponseEntity<Map<String, String>> response =
                examController.generatePdf(1, "Cover", false, false);

        // assertEquals(3, response.getBody().keySet());
        assertEquals(3, response.getBody().size());
    }

    @Test
    void generateLatexPdfTestNull() throws Exception {
        when(examService.buildQuestionForm(1, true, false))
                .thenReturn("\\begin{document}\nexampleLatexQ\n\\end{document}");
        when(examService.buildAnswerForm(1))
                .thenReturn("\\begin{document}\nexampleLatexA\n\\end{documen");
        when(examService.buildReferenceAnswers(1, true, false))
                .thenReturn("\\begin{document}\nexampleLatexR\n\\end{document}");

        Path path = Files.createTempDirectory("latex-forms");

        ResponseEntity<Map<String, String>> response =
                examController.generatePdf(1, "Cover", true, false);

        // assertEquals(3, response.getBody().keySet());
        assertEquals("PDF generation failed", response.getBody().get("error"));
    }

    @Test
    void saveExamTestNoPermission() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);

        ResponseEntity<String> response = examController
                .saveExam(1, "Title", "CSE1200", model);

        assertEquals("User does not have access", response.getBody());
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void saveExamTestSuccessful() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        when(examService.saveNewExamValues(1, "Title", "CSE1200")).thenReturn(true);

        ResponseEntity<String> response = examController
                .saveExam(1, "Title", "CSE1200", model);

        assertEquals("Exam Saved Successfully", response.getBody());
    }

    @Test
    void saveExamTestInternalServerError() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        when(examService.saveNewExamValues(1, "Title", "CSE1200")).thenReturn(false);

        ResponseEntity<String> response = examController
                .saveExam(1, "Title", "CSE1200", model);

        assertEquals("Exam could not be changed", response.getBody());
    }

    @Test
    void addQuestionFromCartNoAccess() {
        assertEquals(HttpStatus.UNAUTHORIZED,
                examController.addQuestionFromCart(1, 123, model).getStatusCode());
    }

    @Test
    void addQuestionFromCartValid() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);
        assertEquals(HttpStatus.OK,
                examController.addQuestionFromCart(1, 123, model).getStatusCode());
        verify(examService).addCartQuestionToExam(1, 123, user);
    }

    @Test
    void startQuestionCartTest() throws Exception {
        when(examService.getExamById(123)).thenReturn(exam);
        assertEquals("redirect:/questions", examController.startQuestionCart(123, model, session));
        assertEquals(new QuestionCart(exam), model.getAttribute("questionCart"));
        assertEquals(new QuestionCart(exam), session.getAttribute("questionCart"));
    }


    @Test
    void noAccessFavourite() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.NOUSER);
        assertEquals(HttpStatus.BAD_REQUEST, examController.examFavourite(1, model).getStatusCode());
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.RESTRICTED);
        assertEquals(HttpStatus.BAD_REQUEST, examController.examFavourite(1, model).getStatusCode());
    }

    @Test
    void favouriteSuccess() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        when(examService.favouriteExam(1, user)).thenReturn(true);
        ResponseEntity<Map<String, Boolean>> response = examController.examFavourite(1, model);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Map.of("favourited", true), response.getBody());
    }

    @Test
    void favouriteExceptionCatch() throws Exception {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        when(examService.favouriteExam(1, user)).thenThrow(new Exception());
        ResponseEntity<Map<String, Boolean>> response = examController.examFavourite(1, model);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void uploadStatisticsCSVTest() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        try (MockedStatic<FileFormatHelper> fileHelper = mockStatic(FileFormatHelper.class)) {
            String csvContent = "question,grade\n1,8\n2,7";
            byte[] csvBytes = csvContent.getBytes();
            MultipartFile file = new MockMultipartFile("stats.csv", "stats.csv", "text/csv", csvBytes);

            List<String[]> returnList = new ArrayList<>();
            fileHelper.when(() -> FileFormatHelper.parseCSV(file)).thenReturn(OperationResult.success(returnList));

            when(examService.setExamStatistics(1, returnList)).thenReturn(OperationResult.success());

            ResponseEntity<String> response = examController.uploadStatistics(1, file, model);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Succesfully set statistics!", response.getBody());

            when(examService.setExamStatistics(1, new ArrayList<>())).thenReturn(OperationResult.failure(
                    "The amount of questions in import data and questions in exam do not match."));

            response = examController.uploadStatistics(1, file, model);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("The amount of questions in import data and questions in exam do not match.", response.getBody());
        }
    }

    @Test
    void uploadStatisticsXLSXTest() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        ResponseEntity<String> response =
                examController.uploadStatistics(1, new MockMultipartFile("stats", (byte[]) null), model);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("User does not have access", response.getBody());

        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.WRITE);

        try (MockedStatic<FileFormatHelper> fileHelper = mockStatic(FileFormatHelper.class)) {
            // Create actual XLSX file to get past Tika detection
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet();
            Row row1 = sheet.createRow(0);
            row1.createCell(0).setCellValue("question");
            row1.createCell(1).setCellValue("grade");
            Row row2 = sheet.createRow(1);
            row2.createCell(0).setCellValue(1);
            row2.createCell(1).setCellValue(8);
            Row row3 = sheet.createRow(2);
            row3.createCell(0).setCellValue(2);
            row3.createCell(1).setCellValue(7);
            workbook.write(out);
            workbook.close();
            byte[] xlsxBytes = out.toByteArray();

            MultipartFile file = new MockMultipartFile("stats.xlsx", "stats.xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", xlsxBytes);

            List<String[]> returnList = new ArrayList<>();
            fileHelper.when(() -> FileFormatHelper.parseXLSX(file)).thenReturn(OperationResult.success(returnList));

            when(examService.setExamStatistics(1, returnList)).thenReturn(OperationResult.success());

            response = examController.uploadStatistics(1, file, model);
            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertEquals("Succesfully set statistics!", response.getBody());

            when(examService.setExamStatistics(1, new ArrayList<>())).thenReturn(OperationResult.failure(
                    "The amount of questions in import data and questions in exam do not match."));

            response = examController.uploadStatistics(1, file, model);
            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertEquals("The amount of questions in import data and questions in exam do not match.", response.getBody());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void uploadStatisticsNoAccessTest() {
        model.addAttribute("user", user);
        when(authenticationService.authenticateExam(user, 1)).thenReturn(Permission.READ);
        ResponseEntity<String> response =
                examController.uploadStatistics(1, new MockMultipartFile("stats", (byte[]) null), model);
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("User does not have access", response.getBody());
    }
}
