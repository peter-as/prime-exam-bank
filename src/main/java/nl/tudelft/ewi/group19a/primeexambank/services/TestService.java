package nl.tudelft.ewi.group19a.primeexambank.services;

import jakarta.transaction.Transactional;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TestService {

    private final DataSource dataSource;

    public TestService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Transactional
    public void createTestDataSQL() {
        try (Connection connection = dataSource.getConnection()) {
            // Load test data
            Resource dataResource = new ClassPathResource("db/test_data_reset.sql");
            ScriptUtils.executeSqlScript(connection, dataResource);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to execute test data scripts", e);
        }
    }

//    private final QuestionRepository questionRepository;
//    private final ExamRepository examRepository;
//    private final UserRepository userRepository;
//    private final CourseRepository courseRepository;
//    private final StatisticsRepository statisticsRepository;
//    private final TagRepository tagRepository;
//    private final RelatedQuestionsRepository relatedQuestionsRepository;
//
//    public TestService(
//            QuestionRepository questionRepository,
//            ExamRepository examRepository,
//            UserRepository userRepository,
//            CourseRepository courseRepository,
//            StatisticsRepository statisticsRepository,
//            TagRepository tagRepository,
//            RelatedQuestionsRepository relatedQuestionsRepository) {
//        this.questionRepository = questionRepository;
//        this.examRepository = examRepository;
//        this.userRepository = userRepository;
//        this.courseRepository = courseRepository;
//        this.statisticsRepository = statisticsRepository;
//        this.tagRepository = tagRepository;
//        this.relatedQuestionsRepository = relatedQuestionsRepository;
//    }

//    @Transactional
//    public void createTestDataSQL() {
//        // Clear all data (order matters)
//        questionRepository.deleteAll();
//        relatedQuestionsRepository.deleteAll();
//        examRepository.deleteAll();
//        userRepository.deleteAll();
//        courseRepository.deleteAll();
//        statisticsRepository.deleteAll();
//        tagRepository.deleteAll();
//
//        // Users
//        User cse2000Teacher = new User("cse2000@domain.nl", "John CSE2000", false,
//                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
//
//        User cse1200Teacher = new User("cse1200@domain.nl", "Paul CSE1200", false,
//                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
//
//        User cse1200TeacherTwo = new User("cse1200Two@domain.nl", "Robert CSE1200", false,
//                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
//
//        User admin = new User("admin@domain.nl", "Administrator", true,
//                new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
//
//        // Courses
//        Course cse2000 = new Course("CSE-2000", new ArrayList<Exam>(), new ArrayList<Tag>(), new ArrayList<Question>());
//        Course cse1200 = new Course("CSE-1200", new ArrayList<Exam>(), new ArrayList<Tag>(), new ArrayList<Question>());
//
//        // Exams
//        Exam examCse2000 = new Exam(LocalDateTime.of(2022, 5, 10, 0, 0), LocalDateTime.now(),
//                "CSE2000 Exam", new ArrayList<>());
//        Exam examCse1200 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE1200 Exam", new ArrayList<>());
//        Exam examCse1200Two = new Exam(LocalDateTime.now(), LocalDateTime.now(), "CSE1200 Exam Two", new ArrayList<>());
//
//        // Questions
//        Question cse2000Question = new Question(LocalDateTime.of(2022, 5, 10, 0, 0), LocalDateTime.now(),
//                "Do you like pancakes?", "Hou je van pannenkoeken?",
//                "Pancakes are my favorite food!", "Pannenkoeken eet ik het liefst!", QuestionType.OPEN,
//                null, new ArrayList<>());
//
//        // Questions
//        Question cse2000QuestionTwo = new Question(LocalDateTime.now(), LocalDateTime.now(),
//                "Do you like cookies?", "Hou je van koekjes?",
//                "Cookies are my favorite food!", "Koekjes eet ik het liefst!", QuestionType.OPEN,
//                null, new ArrayList<>());
//
//        Question cse1200Question = new Question(LocalDateTime.now(), LocalDateTime.now(),
//                "How many bytes are there in a kilobyte?", "Hoeveel bytes zitten er in een kilobyte?",
//                "There are 1000 bytes in a kilobyte!", "Er zitten 1000 bytes in een kilobyte!", QuestionType.OPEN,
//                null, new ArrayList<>());
//
//        Question cse1200QuestionTwo = new Question(LocalDateTime.now(), LocalDateTime.now(),
//                "This question is soooooooooo looooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooong!",
//                "Deze vraag is supeeeeeeeeeeeeeeer laaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaang!",
//                "The answer is also very loooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooong!",
//                "Het antwoord is ook suuuuuuuuuuupeeeeeeeeeeeeeeeer laaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaang!", QuestionType.OPEN,
//                null, new ArrayList<>());
//
//        Question cse1200QuestionThree = new Question(LocalDateTime.now(), LocalDateTime.now(),
//                "How many bits are there in a kilobyte?",
//                "Hoeveel bits zitten er in een kilobyte?",
//                "8000",
//                "8000", QuestionType.OPEN,
//                null, new ArrayList<>());
//
//        RelatedQuestions relatedQuestions = new RelatedQuestions();
//        RelatedQuestions relatedQuestionsTwo = new RelatedQuestions();
//        RelatedQuestions relatedQuestionsThree = new RelatedQuestions();
//        RelatedQuestions relatedQuestionsFour = new RelatedQuestions();
//
//        // Statistics
//        List<Float> scores = new ArrayList<>();
//        scores.add(3f);
//        scores.add(3f);
//        scores.add(3f);
//        scores.add(1f);
//        scores.add(2f);
//        Statistics cse2000QuestionStats = new Statistics(scores, 0.9f, 0.8f);
//
//        List<Float> scores2 = new ArrayList<>();
//        scores2.add(1f);
//        scores2.add(3f);
//        scores2.add(2f);
//        scores2.add(2f);
//        scores2.add(5f);
//        Statistics cse2000QuestionTwoStats = new Statistics(scores2, 0.1f, 0.2f);
//
//        // Tags
//        Tag cse2000Tag = new Tag("CSE-2000", "FFFF00");
//        Tag cse1200Tag = new Tag("CSE-1200", "FFFF00");
//        Tag year2021Tag = new Tag("2021-2022", "FF0000");
//        Tag midtermTag = new Tag("Midterm", "0000FF");
//        Tag q4Tag = new Tag("Q4", "000FF0");
//        Tag q3Tag = new Tag("Q3", "000FF0");
//        Tag longTag = new Tag("Looooooong Tag", "ff0000");
//        Tag anotherTag = new Tag("Another Tag", "00FF00");
//        Tag week3 = new Tag("W3", "00AA00");
//        Tag week4 = new Tag("W4", "00AA00");
//        Tag bytes = new Tag("Bytes", "00CCC0");
//        Tag bits = new Tag("Bits", "00DDD0");
//
//        // Save all
//        cse2000Teacher = userRepository.save(cse2000Teacher);
//        cse1200Teacher = userRepository.save(cse1200Teacher);
//        cse1200TeacherTwo = userRepository.save(cse1200TeacherTwo);
//        admin = userRepository.save(admin);
//        cse2000 = courseRepository.save(cse2000);
//        cse1200 = courseRepository.save(cse1200);
//        examCse2000 = examRepository.save(examCse2000);
//        examCse1200 = examRepository.save(examCse1200);
//        examCse1200Two = examRepository.save(examCse1200Two);
//        cse2000Question = questionRepository.save(cse2000Question);
//        cse2000QuestionStats = statisticsRepository.save(cse2000QuestionStats);
//        cse2000QuestionTwo = questionRepository.save(cse2000QuestionTwo);
//        cse2000QuestionTwoStats = statisticsRepository.save(cse2000QuestionTwoStats);
//        cse1200Question = questionRepository.save(cse1200Question);
//        cse1200QuestionTwo = questionRepository.save(cse1200QuestionTwo);
//        cse1200QuestionThree = questionRepository.save(cse1200QuestionThree);
//        relatedQuestions = relatedQuestionsRepository.save(relatedQuestions);
//        relatedQuestionsTwo = relatedQuestionsRepository.save(relatedQuestionsTwo);
//        relatedQuestionsThree = relatedQuestionsRepository.save(relatedQuestionsThree);
//        relatedQuestionsFour = relatedQuestionsRepository.save(relatedQuestionsFour);
//        cse2000Tag = tagRepository.save(cse2000Tag);
//        cse1200Tag = tagRepository.save(cse1200Tag);
//        year2021Tag = tagRepository.save(year2021Tag);
//        midtermTag = tagRepository.save(midtermTag);
//        q4Tag = tagRepository.save(q4Tag);
//        q3Tag = tagRepository.save(q3Tag);
//        longTag = tagRepository.save(longTag);
//        anotherTag = tagRepository.save(anotherTag);
//        week3 = tagRepository.save(week3);
//        week4 = tagRepository.save(week4);
//        bytes = tagRepository.save(bytes);
//        bits = tagRepository.save(bits);
//
//        // Add Relationships
//        // CSE 2000
//        // Question
//        cse2000Question.setExam(examCse2000);
//        cse2000Question.setOwner(cse2000Teacher);
//        cse2000Question.addTag(cse2000Tag);
//        cse2000Question.addTag(week4);
//        cse2000Question.setStatistics(cse2000QuestionStats);
//        relatedQuestions.addRelatedQuestion(cse2000Question);
//
//        cse2000QuestionTwo.setExam(examCse2000);
//        cse2000QuestionTwo.setOwner(cse2000Teacher);
//        cse2000QuestionTwo.addTag(cse2000Tag);
//        cse2000QuestionTwo.addTag(week3);
//        cse2000QuestionTwo.setStatistics(cse2000QuestionTwoStats);
//        relatedQuestions.addRelatedQuestion(cse2000QuestionTwo);
//
//        // User
//        cse2000Teacher.addCourse(cse2000);
//
//        // Course
//        cse2000.addQuestion(cse2000Question);
//        cse2000.addQuestion(cse2000QuestionTwo);
//        cse2000.addExam(examCse2000);
//
//        // Exam
//        examCse2000.setOwner(cse2000Teacher);
//        examCse2000.addTag(cse2000Tag);
//        examCse2000.addTag(year2021Tag);
//        examCse2000.addTag(midtermTag);
//        examCse2000.addTag(longTag);
//
//        // CSE 1200
//
//        // Question
//        cse1200Question.setExam(examCse1200);
//        cse1200Question.setOwner(cse1200Teacher);
//        cse1200Question.addTag(cse1200Tag);
//        cse1200Question.addTag(bytes);
//        cse1200Question.setStatistics(null);
//        relatedQuestionsTwo.addRelatedQuestion(cse1200Question);
//
//        cse1200QuestionTwo.setExam(examCse1200);
//        cse1200QuestionTwo.setOwner(cse1200Teacher);
//        cse1200QuestionTwo.addTag(cse1200Tag);
//        cse1200QuestionTwo.addTag(longTag);
//        cse1200QuestionTwo.setStatistics(null);
//        relatedQuestionsThree.addRelatedQuestion(cse1200QuestionTwo);
//
//        cse1200QuestionThree.setExam(examCse1200);
//        cse1200QuestionThree.setOwner(cse1200TeacherTwo);
//        cse1200QuestionThree.addTag(cse1200Tag);
//        cse1200QuestionThree.addTag(bits);
//        cse1200QuestionThree.setStatistics(null);
//        relatedQuestionsFour.addRelatedQuestion(cse1200QuestionThree);
//
//        // User
//        cse1200Teacher.addCourse(cse1200);
//        cse1200TeacherTwo.addCourse(cse1200);
//
//        // Course
//        cse1200.addExam(examCse1200);
//        cse1200.addExam(examCse1200Two);
//        cse1200.addQuestion(cse1200Question);
//        cse1200.addQuestion(cse1200QuestionTwo);
//        cse1200.addQuestion(cse1200QuestionThree);
//
//        // Exam
//        examCse1200.setOwner(cse1200Teacher);
//        examCse1200.addTag(cse1200Tag);
//        examCse1200.addTag(anotherTag);
//        examCse1200.addTag(q4Tag);
//
//        examCse1200Two.setOwner(cse1200TeacherTwo);
//        examCse1200Two.addTag(cse1200Tag);
//        examCse1200Two.addTag(q3Tag);
//    }

}
