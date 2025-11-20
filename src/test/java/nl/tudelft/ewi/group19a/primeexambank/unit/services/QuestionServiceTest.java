package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.RelatedQuestionsRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.CourseService;
import nl.tudelft.ewi.group19a.primeexambank.services.QuestionService;
import nl.tudelft.ewi.group19a.primeexambank.services.TagService;
import nl.tudelft.ewi.group19a.primeexambank.unit.models.TestQuestion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class QuestionServiceTest {


    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private CourseService courseService;

    @Mock
    private RelatedQuestionsRepository relatedQuestionsRepository;

    @Mock
    TagService tagService;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    private QuestionService questionService;

    @Test
    public void findAllQuestionsTest() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));
        Question q2 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));

        when(questionRepository.findAll()).thenReturn(List.of(q1, q2));

        List<Question> result = questionService.findAllQuestions();

        assertEquals(List.of(q1, q2), result);
    }

    @Test
    public void findFilteredQuestionsReturnsCorrectlyForNonAdmin() throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yy");

        Tag tag = new Tag("CSE2000", "t1");
        LocalDateTime now = LocalDateTime.now();
        Date lowerDate = sdf.parse("01-01-25");
        Date upperDate = sdf.parse("31-12-25");

        Question question = new Question(now, now,
                "Some descEN", "descNL", "ansEN", "ansNL",
                QuestionType.MCQ, null, new ArrayList<>(List.of(tag)));
        User owner = new User("owner@email", "First", false, List.of(), List.of(), List.of());
        question.setOwner(owner);

        Question question2 = new Question(now, now,
                "otherEN", "otherNL", "ansEN", "ansNL",
                QuestionType.MCQ,  null, new ArrayList<>(List.of(tag)));
        question2.setOwner(owner);

        Course course = new Course("CSE1200", List.of(), List.of(), new ArrayList<>(List.of(question, question2)));
        User user = new User("email", "NonAdmin", false, new ArrayList<>(List.of(course)), List.of(), List.of());

        when(questionRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(question));

        List<Question> result = questionService.findFilteredQuestions(user, "desc", lowerDate, upperDate,
                new String[]{"CSE2000"}, "First", null, null, null, null, null);

        assertEquals(1, result.size());
        assertEquals(question, result.get(0));
        verify(questionRepository).findAll(any(Specification.class));
    }

    @Test
    public void findFilteredQuestionsReturnsEmptyListForNonAdmin() {
        User user = new User("email", "NonAdmin", false, new ArrayList<>(), new ArrayList<>(), new ArrayList<>());

        List<Question> result = questionService.findFilteredQuestions(user, null, null,
                null, null, null, null, null, null, null, null);

        assertEquals(0, result.size());
    }

    @Test
    public void getAccessibleQuestionOwnersReturnsSortedSet() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        LocalDateTime time = LocalDateTime.now();
        Question q1 = new Question(time, time,
                "descEN", "descNL", "ansEN", "ansNL",
                QuestionType.MCQ, null, List.of(tag1));
        Question q2 = new Question(time, time, "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                st1, List.of(tag1, tag2));

        User owner1 = new User("email1", "Anna", false, List.of(), List.of(), List.of());
        User owner2 = new User("email2", "Zoe", false, List.of(), List.of(), List.of());
        q1.setOwner(owner2);
        q2.setOwner(owner1);

        User requestingUser = new User("email", "Requester", false, List.of(), List.of(), List.of());

        when(questionRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(q1, q2));

        Set<User> owners = questionService.getAccessibleQuestionOwners(requestingUser);
        List<User> sortedList = new ArrayList<>(owners);

        assertEquals(2, owners.size());
        assertEquals("Anna", sortedList.get(0).getName());  // TreeSet sorted by UserNameComparator
        assertEquals("Zoe", sortedList.get(1).getName());
    }

    @Test
    public void getAccessibleQuestionTagsReturnsSortedTags() {
        Tag tag1 = new Tag("Databases", "t2");

        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>(List.of(tag1)));
        Course course = new Course("CSE1200", List.of(), List.of(), new ArrayList<>(List.of(question)));

        User user = new User("email", "User", false, new ArrayList<>(List.of(course)), List.of(), List.of());

        when(questionRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(question));

        Set<Tag> result = questionService.getAccessibleQuestionTags(user);

        assertEquals(1, result.size());
        Iterator<Tag> it = result.iterator();
        assertEquals("Databases", it.next().getName());
    }





    @Test
    public void findQuestionByIdReturnsNull() {
        when(questionRepository.findById(anyInt())).thenReturn(Optional.empty());

        Question result = questionService.findQuestionById(1);

        assertNull(result);
    }

    @Test
    public void findQuestionByIdReturnsValidQuestion() {
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of());

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));

        Question result = questionService.findQuestionById(q1.getQuestionId());

        assertEquals(q1, result);
    }

    @Test
    public void findAndDeleteQuestionThrowsException() {
        when(questionRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> questionService.findAndDeleteQuestion(1));
    }

    @Test
    public void findAndDeleteQuestionTest() throws Exception {
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of());

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));

        Question result = questionService.findAndDeleteQuestion(q1.getQuestionId());

        verify(questionRepository, times(1)).deleteById(q1.getQuestionId());

        assertEquals(q1, result);
    }

    @Test
    public void createQuestionForUser() {
        User user = new User("email", "First Name", false, List.of(), List.of(), List.of());
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.OPEN,
                null, new ArrayList<>());
        question.setOwner(user);

        Question result = questionService.createQuestionForUser(user);

        verify(relatedQuestionsRepository, times(1)).save(new RelatedQuestions());
        verify(questionRepository, times(1)).save(question);

        assertEquals(question, result);
    }

    @Test
    public void updateQuestionThrowsException() {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.OPEN,
                null, new ArrayList<>());

        when(questionRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> questionService.updateQuestion(question, 1, List.of(), List.of(),
                List.of("", "", "", "")));
    }

    @Test
    public void updateQuestionTest() throws Exception {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.OPEN,
                null, new ArrayList<>());

        Question newQuestion = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of());

        Course course = new Course("CSE1200", List.of(), List.of(), new ArrayList<>(List.of(question)));

        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));
        doNothing().when(tagService).updateQuestionTags(newQuestion, List.of());

        Question result = questionService.updateQuestion(newQuestion, question.getQuestionId(),
                new ArrayList<>(List.of("CSE1200")), List.of(),
                List.of("", "", "", ""));

        verify(questionRepository, times(1)).save(any(Question.class));
        verify(courseService, times((1))).updateQuestionCourses(any(Question.class), eq(List.of(course.getCourseId())));

        assertEquals(newQuestion.getDescriptionEN(), result.getDescriptionEN());
        assertEquals(newQuestion.getAnswerEN(), result.getAnswerEN());
        assertEquals(newQuestion.getDescriptionNL(), result.getDescriptionNL());
        assertEquals(newQuestion.getAnswerNL(), result.getAnswerNL());
        assertEquals(newQuestion.getQuestionType(), result.getQuestionType());
    }

    @Test
    public void updateQuestionTestMCQ() throws Exception {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.BOX,
                null, new ArrayList<>());

        Question newQuestion = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of());
        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));
        doNothing().when(tagService).updateQuestionTags(newQuestion, List.of());
        Question result = questionService.updateQuestion(newQuestion, question.getQuestionId(),
                new ArrayList<>(List.of("CSE1200")), List.of(),
                List.of("", "", "", ""));
        assertEquals(newQuestion.getQuestionType(), result.getQuestionType());
    }

    @Test
    public void updateQuestionTestOPEN() throws Exception {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.BOX,
                null, new ArrayList<>());

        Question newQuestion = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.OPEN,
                null, List.of());
        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));
        doNothing().when(tagService).updateQuestionTags(newQuestion, List.of());
        Question result = questionService.updateQuestion(newQuestion, question.getQuestionId(),
                new ArrayList<>(List.of("CSE1200")), List.of(),
                List.of("", "", "", ""));
        assertEquals(newQuestion.getQuestionType(), result.getQuestionType());
    }

    @Test
    public void updateQuestionTestBOX() throws Exception {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.MCQ,
                null, new ArrayList<>());

        Question newQuestion = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.BOX,
                null, List.of());
        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));
        doNothing().when(tagService).updateQuestionTags(newQuestion, List.of());
        Question result = questionService.updateQuestion(newQuestion, question.getQuestionId(),
                new ArrayList<>(List.of("CSE1200")), List.of(),
                List.of("", "", "", ""));
        assertEquals(newQuestion.getQuestionType(), result.getQuestionType());
    }

    @Test
    public void updateQuestionTestLATEX() throws Exception {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "", "",
                "", "", QuestionType.BOX,
                null, new ArrayList<>());

        Question newQuestion = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.LATEX,
                null, List.of());
        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));
        doNothing().when(tagService).updateQuestionTags(newQuestion, List.of());
        Question result = questionService.updateQuestion(newQuestion, question.getQuestionId(),
                new ArrayList<>(List.of("CSE1200")), List.of(),
                List.of("", "", "", ""));
        assertEquals(newQuestion.getQuestionType(), result.getQuestionType());
    }

    @Test
    public void duplicateQuestionThrowsException() {
        User user = new User("email", "First Name", false, List.of(), List.of(), List.of());

        when(questionRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> questionService.duplicateQuestion(1, user));
    }

    @Test
    public void duplicateQuestionTest() throws Exception {
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of());
        q1.setRelatedQuestions(new RelatedQuestions());

        Course course = new Course("CSE1200", List.of(), List.of(), new ArrayList<>(List.of(q1)));
        User user = new User("email", "First Name", false, List.of(course), List.of(), List.of());

        when(questionRepository.findById(q1.getQuestionId())).thenReturn(Optional.of(q1));
        when(courseService.findAllCourses()).thenReturn(List.of(course));

        Question result = questionService.duplicateQuestion(q1.getQuestionId(), user);

        verify(questionRepository, times(1)).save(any(Question.class));
        verify(courseService, times(1)).newQuestionCourses(any(Question.class), eq(List.of(course)));

        assertEquals(q1.getDescriptionEN(), result.getDescriptionEN());
        assertEquals(q1.getDescriptionNL(), result.getDescriptionNL());
        assertEquals(q1.getAnswerEN(), result.getAnswerEN());
        assertEquals(q1.getAnswerNL(), result.getAnswerNL());
        assertEquals(q1.getQuestionType(), result.getQuestionType());
        assertEquals(q1.getTags(), result.getTags());
    }

    @Test
    public void deleteQuestionNullQuestion() {
        when(questionRepository.findById(anyInt())).thenReturn(Optional.empty());

        boolean result = questionService.deleteQuestion(1);

        assertFalse(result);
    }

    @Test
    public void deleteQuestionHasExamNotNull() {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, List.of());
        Exam exam = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam title", List.of());
        question.setExam(exam);

        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));

        boolean result = questionService.deleteQuestion(question.getQuestionId());

        assertFalse(result);
    }

    @Test
    public void deleteQuestionReturnsTrue() {
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>(List.of(tag1, tag2)));
        Question question2 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>(List.of(tag1, tag2)));
        User user = new User("email", "First Name", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        question.setOwner(user);

        RelatedQuestions rq = new RelatedQuestions();
        rq.addRelatedQuestion(question);
        rq.addRelatedQuestion(question2);

        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));

        boolean result = questionService.deleteQuestion(question.getQuestionId());

        verify(relatedQuestionsRepository, times(1)).delete(rq);
        verify(courseService, times(1)).removeQuestionFromCourses(question, courseService.findAllCourses());
        verify(questionRepository, times(1)).delete(question);

        assertTrue(result);
    }

    @Test
    public void deleteQuestionReturnsTrueNoFields() {
        Question question = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, null);
        Question question2 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, null);

        RelatedQuestions rq = new RelatedQuestions();
        rq.addRelatedQuestion(question);
        rq.addRelatedQuestion(question2);

        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));

        boolean result = questionService.deleteQuestion(question.getQuestionId());

        verify(relatedQuestionsRepository, times(0)).delete(rq);
        verify(courseService, times(1)).removeQuestionFromCourses(question, courseService.findAllCourses());
        verify(questionRepository, times(1)).delete(question);
        assertTrue(result);
    }

    @Test
    public void findMyQuestionsReturnsOnlyOwnedQuestions() {
        Tag tag1 = new Tag("Algorithms", "aaaaaa");
        Tag tag2 = new Tag("Databases", "bbbbbb");

        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(),
                "desc1", "descNL1", "ans1", "ansNL1", QuestionType.MCQ, null, List.of(tag1));

        Course course = new Course("CSE1200", List.of(), List.of(), new ArrayList<>(List.of(q1)));
        User user = new User("myemail@example.com", "Alice", false, new ArrayList<>(List.of(course)), List.of(), List.of());
        q1.setOwner(user);

        User otherUser = new User("someoneelse@example.com", "Bob", false,
                new ArrayList<>(List.of(course)), List.of(), List.of());
        Question q2 = new Question(LocalDateTime.now(), LocalDateTime.now(),
                "desc2", "descNL2", "ans2", "ansNL2", QuestionType.MCQ, null, List.of(tag2));
        q2.setOwner(otherUser);

        when(questionRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(q1, q2));

        List<Question> result = questionService.findMyQuestions(user, null, null);

        assertEquals(1, result.size());
        assertEquals(q1, result.get(0));
    }

    @Test
    public void deleteNoDirectory() {
        List<String> latexFields = List.of(
                "\\includegraphics[width=0.5\\textwidth]{images/-1/used.png}"
        );
        assertDoesNotThrow(() -> questionService.deleteUnusedImages(-1, latexFields));
    }

    @Test
    public void deleteUnusedImages() throws IOException {
        Path imageDir = Paths.get("src/main/resources/images/-1");
        Files.createDirectories(imageDir);

        Path usedImage = imageDir.resolve("used.png");
        Path unusedImage = imageDir.resolve("unused.png");
        Files.createFile(usedImage);
        Files.createFile(unusedImage);

        List<String> latexFields = List.of(
                "\\includegraphics[width=0.5\\textwidth]{images/-1/used.png}"
        );

        questionService.deleteUnusedImages(-1, latexFields);

        assertTrue(Files.exists(usedImage));
        assertFalse(Files.exists(unusedImage));
        deleteTest();
    }

    @Test
    public void allImagesUsedNoDelete() throws IOException {
        Path imageDir = Paths.get("src/main/resources/images/-1");
        Files.createDirectories(imageDir);

        Path usedImage = imageDir.resolve("used.png");
        Path used2 = imageDir.resolve("used2.png");
        Files.createFile(usedImage);
        Files.createFile(used2);

        List<String> latexFields = List.of(
                "\\includegraphics[width=0.5\\textwidth]{images/-1/used.png}\\n" +
                        "\\includegraphics[width=0.5\\textwidth]{images/-1/used2.png}"
        );

        questionService.deleteUnusedImages(-1, latexFields);

        assertTrue(Files.exists(usedImage));
        assertTrue(Files.exists(used2));
        deleteTest();
    }

    private void deleteTest() throws IOException {
        Path images = Paths.get("src/main/resources/images");
        Path testQuestion = images.resolve("-1");

        if (Files.exists(testQuestion)) {
            Files.walk(testQuestion).sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            System.out.println("error");
                        }
                    });
        }
        if (Files.exists(testQuestion)) {
            Files.deleteIfExists(testQuestion);
        }
    }

    @Test
    public void uploadSuccess() throws IOException {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(false);
        when(file.getOriginalFilename()).thenReturn("test_image.png");
        byte[] inputStream = "test_image.png".getBytes();
        when(file.getInputStream()).thenReturn(new ByteArrayInputStream(inputStream));

        Path path = Paths.get("src/main/resources/images/-1");
        String filePath = questionService.uploadImage(-1, file);
        assertEquals("images/-1/test_image.png", filePath);
        assertTrue(Files.exists(path));
        deleteTest();
    }

    @Test
    public void emptyUpload() {
        MultipartFile file = Mockito.mock(MultipartFile.class);
        when(file.isEmpty()).thenReturn(true);
        assertThrows(Exception.class, () -> questionService.uploadImage(-1, file));
    }

    @Test
    public void duplicateFolderTest() throws Exception {
        Question question = new Question(LocalDateTime.now(), LocalDateTime.now(),
                "\\includegraphics[width=0.5\\textwidth]{images/-1/figure.png}",
                "\\includegraphics[width=0.5\\textwidth]{images/-1/figure.png}",
                "\\includegraphics[width=0.5\\textwidth]{images/-1/figure.png}",
                "\\includegraphics[width=0.5\\textwidth]{images/-1/figure.png}",
                QuestionType.MCQ, null, new ArrayList<>());
        Field field = Question.class.getDeclaredField("questionId");
        field.setAccessible(true);
        field.set(question, -1);
        RelatedQuestions relatedQuestions = new RelatedQuestions();
        relatedQuestions.addRelatedQuestion(question);
        Path dir = Paths.get("src/main/resources/images/-1");
        Files.createDirectories(dir);
        Path image = dir.resolve("figure.png");
        Files.writeString(image, "test image");
        User user = new User("email@domain.nl", "name name", false, new ArrayList<>(),
                new ArrayList<>(), new ArrayList<>());
        when(questionRepository.findById(question.getQuestionId())).thenReturn(Optional.of(question));
        when(courseService.findAllCourses()).thenReturn(List.of());
        Question duplicated = questionService.duplicateQuestion(question.getQuestionId(), user);

        Path duplicatedDir = Paths.get("src/main/resources/images/" + duplicated.getQuestionId());
        Path duplicatedImage = duplicatedDir.resolve("figure.png");
        assertTrue(Files.exists(duplicatedImage));

        String expectedPath = "images/" + duplicated.getQuestionId() + "/figure.png";
        assertTrue(duplicated.getDescriptionEN().contains(expectedPath));
        assertTrue(duplicated.getAnswerEN().contains(expectedPath));

        Files.walk(dir).sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        Files.walk(duplicatedDir).sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());


    }

    @Test
    public void renderImageCopiesAndRewritesPaths() throws IOException {
        Path dir = Paths.get("src/main/resources/images/-1");
        Files.createDirectories(dir);
        Path image = dir.resolve("figure.png");
        Files.writeString(image, "test image");

        String latex = "\\includegraphics[width=0.5\\textwidth]{images/-1/figure.png}";
        List<String> latexTexts = new ArrayList<>(List.of(latex));

        Path tempDir = Files.createTempDirectory("render-test");
        List<String> updatedLatex = questionService.renderImage(tempDir, latexTexts);

        Path copiedImage = tempDir.resolve("figure.png");
        assertTrue(Files.exists(copiedImage));
        assertEquals(1, updatedLatex.size());
        assertTrue(updatedLatex.get(0).contains("figure.png"));
        assertFalse(updatedLatex.get(0).contains("images/-1"));

        Files.deleteIfExists(copiedImage);
        Files.deleteIfExists(tempDir);
        Files.deleteIfExists(image);
        Files.deleteIfExists(dir);
    }

    @Test
    public void noQuestion() {
        User user = new User("email@domain.nl", "name", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        when(questionRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(Exception.class, () -> questionService.favouriteQuestion(1, user));
    }

    @Test
    public void favouriteQuestionContained() throws Exception {
        User user = new User("email@domain.nl", "name", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>());
        when(questionRepository.findById(1)).thenReturn(Optional.of(q1));
        user.addFavouriteQuestion(q1);
        assertFalse(questionService.favouriteQuestion(1, user));
    }

    @Test
    public void favouriteQuestionNotContained() throws Exception {
        User user = new User("email@domain.nl", "name", false,
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "Dutch Description", "English Answer", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>());
        when(questionRepository.findById(1)).thenReturn(Optional.of(q1));
        assertTrue(questionService.favouriteQuestion(1, user));
    }

}

