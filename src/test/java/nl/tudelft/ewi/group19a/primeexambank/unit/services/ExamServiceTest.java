package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.*;
import nl.tudelft.ewi.group19a.primeexambank.services.ExamService;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.unit.controllers.MockModel;
import nl.tudelft.ewi.group19a.primeexambank.util.OperationResult;
import nl.tudelft.ewi.group19a.primeexambank.util.parser.StatisticsParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.rsocket.RSocketProperties;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.ui.Model;

import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ExamServiceTest {

    @Mock
    private Exam exam;

    @Mock
    private ExamRepository examRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StatisticsRepository statisticsRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuestionService questionService;

    @InjectMocks
    private ExamService examService;

    Model model;

    User user;

    Question questionId1;

    Course course;

    @BeforeEach
    void setup() {
        model = new MockModel();
        user = new User("User@domain.nl", "First Last", false, new ArrayList<>(), new ArrayList<>(),
                new ArrayList<>());
        questionId1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "id=1", "",
                "", "", QuestionType.OPEN,
                null, new ArrayList<>());
        questionId1.setExam(exam);
        course = mock(Course.class);

    }

    @Test
    public void addCartQuestionToExamTest() throws Exception {
        user.addCourse(course);

        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(examRepository.findCourseByExamId(1)).thenReturn(Optional.of(course));
        when(questionService.duplicateQuestion(123, user)).thenReturn(questionId1);
        when(tagRepository.findById(course.getCourseId())).thenReturn(Optional.empty());

        examService.addCartQuestionToExam(1, 123, user);

        verify(questionRepository, times(1)).save(questionId1);
    }

    @Test
    public void getCourseOfExamTest() {
        when(examRepository.findCourseByExamId(1)).thenReturn(Optional.of(course));

        assertEquals(Optional.of(course), examService.getCourseOfExam(1));
    }

    @Test
    public void findFilteredExamsTest() {
        Exam exam1 = mock();
        Exam exam2 = mock();
        User user1 = mock();
        List<Exam> exams = Arrays.asList(exam1, exam2);

        // Mock the repository calls
        when(examRepository.findAccessibleExamsOfUser(user1)).thenReturn(exams);
        when(examRepository.findAll(any(Specification.class))).thenReturn(exams);

        examService.findFilteredExams(user1, null, null, null, null, null);

        verify(examRepository).findAccessibleExamsOfUser(user1);
        verify(examRepository).findAll(any(Specification.class));
        verify(user1, times(2)).isAdmin();
    }

    @Test
    public void getAccessibleOwnersTest() {
        Exam exam1 = mock();
        Exam exam2 = mock();
        Exam exam3 = mock();
        User user1 = mock();
        User user2 = mock();
        User user3 = mock();

        when(user1.getName()).thenReturn("User1");
        when(user2.getName()).thenReturn("User2");
        when(user3.getName()).thenReturn("User3");

        List<Exam> exams = Arrays.asList(exam3, exam1, exam2);

        when(examRepository.findAll(any(Specification.class))).thenReturn(exams);
        when(exam1.getOwner()).thenReturn(user1);
        when(exam2.getOwner()).thenReturn(user2);
        when(exam3.getOwner()).thenReturn(user3);

        Set<User> results = examService.getAccessibleExamOwners(user1);

        assertEquals(results.stream().toList(), List.of(user1, user2, user3));
    }

    @Test
    public void getAccessibleExamTagsTest() {
        Exam exam1 = mock();
        Exam exam2 = mock();
        Exam exam3 = mock();
        Tag tag1 = mock();
        Tag tag2 = mock();
        Tag tag3 = mock();
        Tag tag4 = mock();
        User user1 = mock();

        when(tag1.getName()).thenReturn("Tag1");
        when(tag2.getName()).thenReturn("Tag2");
        when(tag3.getName()).thenReturn("Tag3");
        when(tag4.getName()).thenReturn("Tag4");

        List<Exam> exams = Arrays.asList(exam3, exam1, exam2);

        when(examRepository.findAll(any(Specification.class))).thenReturn(exams);
        when(exam1.getTags()).thenReturn(List.of(tag4, tag2));
        when(exam2.getTags()).thenReturn(List.of(tag2, tag3));
        when(exam3.getTags()).thenReturn(List.of(tag1, tag4));

        Set<Tag> results = examService.getAccessibleExamTags(user1);

        assertEquals(results.stream().toList(), List.of(tag1, tag2, tag3, tag4));
    }

    @Test
    public void createExamForUser_checkIfExamSavedTest() {
        User user1 = mock();
        examService.createExamForUser(user1, "exam title");
        verify(examRepository).save(any(Exam.class));
    }

    @Test
    public void findMyExamsTest() {
        Exam exam1 = mock();
        Exam exam2 = mock();
        Exam exam3 = mock();
        User user1 = mock();
        User user2 = mock();

        when(user1.getEmail()).thenReturn("email1");
        when(user2.getEmail()).thenReturn("email2");

        when(exam1.getOwner()).thenReturn(user1);
        when(exam2.getOwner()).thenReturn(user1);
        when(exam3.getOwner()).thenReturn(user2);

        List<Exam> exams = Arrays.asList(exam3, exam1, exam2);

        when(examRepository.findAll(any(Specification.class))).thenReturn(exams);

        List<Exam> results = examService.findMyExams(user1, null, null);

        assertEquals(results, List.of(exam1, exam2));
    }

    @Test
    public void findSharedExamsTest() {
        Exam exam1 = mock();
        Exam exam2 = mock();
        Exam exam3 = mock();
        User user1 = mock();
        User user2 = mock();

        when(user1.getEmail()).thenReturn("email1");
        when(user2.getEmail()).thenReturn("email2");

        when(exam1.getOwner()).thenReturn(user1);
        when(exam2.getOwner()).thenReturn(user1);
        when(exam3.getOwner()).thenReturn(user2);

        List<Exam> exams = Arrays.asList(exam3, exam1, exam2);

        when(examRepository.findAll(any(Specification.class))).thenReturn(exams);

        List<Exam> results = examService.findSharedExams(user1, null, null);

        assertEquals(results, List.of(exam3));
    }

    @Test
    public void addQuestionToExamTest() throws Exception {
        user.addCourse(course);

        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(questionService.createQuestionForUser(user)).thenReturn(questionId1);

        examService.addQuestionToExam(1, user);

        verify(questionRepository, times(1)).save(questionId1);
    }

    @Test
    public void addQuestionToExamWithCourseTest() throws Exception {
        Course course1 = mock();
        user.addCourse(course1);

        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(examRepository.findCourseByExamId(1)).thenReturn(Optional.of(course1));
        when(questionService.createQuestionForUser(user)).thenReturn(questionId1);
        when(course1.getCourseId()).thenReturn("course1");

        examService.addQuestionToExam(1, user);

        verify(questionRepository, times(1)).save(questionId1);
        verify(tagRepository).findById("course1");
    }

    @Test
    public void addQuestionToExamTestNoCourse() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(questionService.createQuestionForUser(user)).thenReturn(questionId1);

        examService.addQuestionToExam(1, user);

        verify(questionRepository, times(1)).save(questionId1);
    }

    @Test
    public void deleteQuestionFromExamTest() {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question mockQuestion1 = mock(Question.class);
        when(mockQuestion1.getQuestionId()).thenReturn(1);
        mockQuestion1.setExam(exam);

        Question mockQuestion2 = mock(Question.class);
        when(mockQuestion2.getQuestionId()).thenReturn(2);
        mockQuestion2.setExam(exam);

        Question mockQuestion3 = mock(Question.class);
        mockQuestion3.setExam(exam);

        when(exam.getQuestions()).thenReturn(List.of(mockQuestion1, mockQuestion2, mockQuestion3));

        assertEquals(3, exam.getQuestions().size());

        examService.deleteQuestionFromExam(1, 2);
        assertNull(mockQuestion2.getExam());

        verify(mockQuestion2).removeFromExam();
        verify(examRepository).save(exam);
    }

    @Test
    public void deleteNonExistentExamTest() {
        when(examRepository.findById(2)).thenReturn(Optional.empty());
        examService.deleteQuestionFromExam(2, 1);

        //verifyNoInteractions(Exam.class);
        verify(examRepository, times(0)).save(any(Exam.class));
    }

    @Test
    public void getExamByIdTest() throws Exception {
        Exam e1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam title", List.of());

        when(examRepository.findById(e1.getExamId())).thenReturn(Optional.of(e1));

        Exam result = examService.getExamById(e1.getExamId());

        assertEquals(e1, result);
    }

    @Test
    public void getExamByIdTestError() {
        when(examRepository.findById(2)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> examService.getExamById(2));
    }

    @Test
    public void swapExamQuestionsTest() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        examService.swapExamQuestions(1, 3, 4);

        verify(exam).swapQuestions(3, 4);
        verify(examRepository).save(exam);
    }

    // ExamService.buildQuestionForm() tests

    @Test
    public void buildQuestionFormTestEN() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));

        String expected = "1. descriptionEN1\\newline\\newline " +
                "2. descriptionEN2\\newline\\newline " +
                "3. descriptionEN3\\newline\\newline ";

        expected += """
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}\\end{document}
                """;

        assertEquals(expected, examService.buildQuestionForm(1, true, false));
    }

    @Test
    public void buildQuestionFormTestNL() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));

        String expected = "1. descriptionNL1\\newline\\newline " +
                "2. descriptionNL2\\newline\\newline " +
                "3. descriptionNL3\\newline\\newline ";

        expected += """
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}\\end{document}
                """;

        assertEquals(expected, examService.buildQuestionForm(1, false, true));
    }

    @Test
    public void buildQuestionFormTestBoth() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));

        String expected = "1. descriptionEN1\\newline\\newline descriptionNL1\\newline\\newline " +
                "2. descriptionEN2\\newline\\newline descriptionNL2\\newline\\newline " +
                "3. descriptionEN3\\newline\\newline descriptionNL3\\newline\\newline ";

        expected += """
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}\\end{document}
                """;

        assertEquals(expected, examService.buildQuestionForm(1, true, true));
    }

    // ExamService.buildAnswerForm() tests

    @Test
    public void buildAnswerFormTestEN() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);
        question1.setForm("type1");

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);
        question2.setForm("type2");

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);
        question3.setForm("type3");

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));
        String expectedString = """
                \\documentclass{article}
                \\usepackage{graphicx}
                \\usepackage[a4paper]{geometry}
                \\usepackage{a4wide, fleqn, amsmath}
                \\usepackage{graphicx}
                \\usepackage{mhchem}
                \\usepackage{amsfonts}
                \\usepackage{amsmath,amsthm,amssymb,amsfonts}
                \\usepackage{enumerate,mathrsfs}
                \\usepackage{hyperref}
                \\usepackage{tikz}
                \\usepackage{graphicx}
                \\usepackage{xcolor}
                \\usepackage[labelformat=empty]{caption}
                \\usepackage{a4wide}
                \\usepackage[cmtip,all]{xy}
                \\usepackage{tikz, xparse}
                \\pagestyle{empty}
                \\addtolength{\\oddsidemargin}{-.875in}
                \\addtolength{\\evensidemargin}{-.875in}
                \\addtolength{\\textwidth}{1.75in}
                \\addtolength{\\topmargin}{-.875in}
                \\addtolength{\\textheight}{1.75in}
                \\begin{document}
                $\\left.\\right.$
                \\vspace{-1.5cm}
                \\begin{center}
                \\huge{Answer sheet}
                \\end{center}
                \\thispagestyle{empty}
                \\vspace{8cm}
                1. \\\\
                type1\\newline\\newline\s
                2. \\\\
                type2\\newline\\newline\s
                3. \\\\
                type3\\newline\\newline\s
                \\end{document}""";

        assertEquals(expectedString, examService.buildAnswerForm(1));
    }

    // ExamService.buildReferenceAnswers() tests

    @Test
    public void buildReferenceFormTestEN() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));

        String expected = """
                1. descriptionEN1\\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerEN1
                                
                }
                } \\newline\\newline 2. descriptionEN2\\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerEN2
                                
                }
                } \\newline\\newline 3. descriptionEN3\\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerEN3
                                
                }
                } \\newline\\newline\s""";

        expected += """
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}\\end{document}""";

        assertEquals(expected, examService.buildReferenceAnswers(1, true, false));
    }

    @Test
    public void buildReferenceFormTestNL() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));

        String expected = """
                1. descriptionNL1 \\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerNL1}
                } \\newline\\newline 2. descriptionNL2 \\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerNL2}
                } \\newline\\newline 3. descriptionNL3 \\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerNL3}
                } \\newline\\newline\s""";

        expected += """
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}\\end{document}""";

        assertEquals(expected, examService.buildReferenceAnswers(1, false, true));
    }

    @Test
    public void buildReferenceFormTestBoth() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));

        Question question1 = new Question(null, null,
                "descriptionEN1", "descriptionNL1",
                "answerEN1", "answerNL1", null,
                null, null);

        Question question2 = new Question(null, null,
                "descriptionEN2", "descriptionNL2",
                "answerEN2", "answerNL2", null,
                null, null);

        Question question3 = new Question(null, null,
                "descriptionEN3", "descriptionNL3",
                "answerEN3", "answerNL3", null,
                null, null);

        when(exam.getQuestions()).thenReturn(List.of(question1, question2, question3));

        String expected = """
                1. descriptionEN1\\newline \\newline descriptionNL1 \\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerEN1
                                
                answerNL1}
                } \\newline\\newline 2. descriptionEN2\\newline \\newline descriptionNL2 \\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerEN2
                                
                answerNL2}
                } \\newline\\newline 3. descriptionEN3\\newline \\newline descriptionNL3 \\newline \\newline \\fbox{
                \\parbox{1.0\\linewidth}{answerEN3
                                
                answerNL3}
                } \\newline\\newline\s""";

        expected += """
                \\vfill
                \\begin{center}
                    \\textit{End of the exam}
                \\end{center}\\end{document}""";

        assertEquals(expected, examService.buildReferenceAnswers(1, true, true));
    }

    // ExamService.saveNewExamValues() tests

    @Test
    public void saveNewExamValuesTest() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(courseRepository.findById("CSE1200")).thenReturn(Optional.of(course));

        assertTrue(examService.saveNewExamValues(1, "Title", "CSE1200"));

        verify(exam, times(1)).setTitle("Title");
        verify(course, times(1)).addExam(exam);
        verify(examRepository, times(1)).save(exam);
    }

    @Test
    public void saveNewExamValuesTestNullCourse() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(courseRepository.findById("CSE1200")).thenReturn(Optional.empty());

        assertFalse(examService.saveNewExamValues(1, "Title", "CSE1200"));

        verifyNoInteractions(course);
        verifyNoMoreInteractions(examRepository);
    }

    @Test
    public void saveNewExamValuesTestException() throws Exception {
        when(examRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () ->
                examService.saveNewExamValues(2, "Title", "CSE1200"));
    }

    @Test
    void setExamStatisticsTest() {
        Question question = mock();

        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        when(exam.getQuestions()).thenReturn(List.of(question, question));

        List<Statistics> statsList = new ArrayList<>();
        Statistics stats = new Statistics(null, 0.5f, 0.5f);
        statsList.add(stats);

        List<String[]> input = new LinkedList<>();
        input.add(new String[] {"1", "1", "1"});

        try (MockedStatic<StatisticsParser> parser = mockStatic(StatisticsParser.class)) {
            parser.when(() -> StatisticsParser.parse(any(List.class))).thenReturn(statsList);

            OperationResult<Void> result = examService.setExamStatistics(1, input);
            assertFalse(result.isSuccess());
            assertEquals("The amount of questions in import data and questions in exam do not match.", result.getErrorMessage());

            when(exam.getQuestions()).thenReturn(List.of(question));
            when(question.getStatistics()).thenReturn(null);

            examService.setExamStatistics(1, input);

            verify(questionRepository).save(question);
            verify(question).setStatistics(stats);

            Statistics mockStats = mock();
            when(question.getStatistics()).thenReturn(mockStats);

            result = examService.setExamStatistics(1, input);

            verify(mockStats).setRit(0.5f);
            verify(mockStats).setRir(0.5f);
            verify(mockStats).setScores(null);
            verify(statisticsRepository).save(mockStats);
            verify(questionRepository, atLeastOnce()).save(question);

            assertTrue(result.isSuccess());
        }

    }

    @Test
    public void noExam() {
        when(examRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> examService.favouriteExam(1, user));
    }

    @Test
    public void favouriteExamContained() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        user.addFavouriteExam(exam);
        assertFalse(examService.favouriteExam(1, user));
    }

    @Test
    public void favouriteExamNotContained() throws Exception {
        when(examRepository.findById(1)).thenReturn(Optional.of(exam));
        assertTrue(examService.favouriteExam(1, user));
    }
}