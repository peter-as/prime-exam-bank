package nl.tudelft.ewi.group19a.primeexambank.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.ExamRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static java.util.Optional.empty;

@Service
public class AuthenticationService {


    private final CourseRepository courseRepository;
    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    /**
     * Constructor for the Authentication Service - Autowired with Spring
     *
     * @param courseRepository   - the Course repository
     * @param examRepository     - the Exam repository
     * @param questionRepository - the Question repository
     */

    public AuthenticationService(CourseRepository courseRepository,
                                 ExamRepository examRepository, QuestionRepository questionRepository) {
        this.courseRepository = courseRepository;
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }


    /**
     * Gets course from the database - used to update the course
     *
     * @param courseId - Course ID to update
     * @return - The fresh course object
     * @throws Exception - In case course is not in DB
     */
    private Course getCourse(String courseId) throws Exception {
        Optional<Course> courseUpdated = courseRepository.findById(courseId);
        if (courseUpdated.isPresent()) {
            return courseUpdated.get();
        }
        throw new Exception("Course not in database");
    }

    /**
     * Gets exam from the database - used to update the exam
     *
     * @param examId - Exam ID to update
     * @return - The fresh exam object
     * @throws Exception - In case exam is not in DB
     */
    private Exam getExam(Integer examId) throws Exception {
        Optional<Exam> examUpdated = examRepository.findById(examId);
        if (examUpdated.isPresent()) {
            return examUpdated.get();
        }
        throw new Exception("Exam not in database");
    }

    /**
     * Gets question from the database - used to update the question
     *
     * @param questionId - Question ID to update
     * @return - The fresh question object
     * @throws Exception - In case question is not in DB
     */
    private Question getQuestion(Integer questionId) throws Exception {
        Optional<Question> questionUpdated = questionRepository.findById(questionId);
        if (questionUpdated.isPresent()) {
            return questionUpdated.get();
        }
        throw new Exception("Question not in database");
    }

    /**
     * General authenticate user method.
     *
     * @param user - User to authenticate
     * @return  NOUSER if user doesn't exist,
     *          WRITE if user is admin.
     *          READ if user exists.
     */
    public Permission authenticateUser(User user) {
        if (user == null) return Permission.NOUSER;
        if (user.isAdmin()) return Permission.WRITE;
        return Permission.READ;
    }

    /**
     * Authenticates user based on the course.
     *
     * @param user     - User to authenticate
     * @param courseId - Course ID to check
     * @return  NOUSER if user is null,
     *          WRITE - if user is admin,
     *          READ - if user has access to the course
     *          RESTRICTED otherwise
     */
    public Permission authenticateCourse(User user, String courseId) {
        if (user == null) return Permission.NOUSER;
        if (user.isAdmin()) return Permission.WRITE;
        Course course;
        try {
            course = getCourse(courseId); // Updates course by getting it from DB
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Permission.RESTRICTED;
        }

        for (UserCoursePermission ucp : user.getCoursePermissions()) {
            if (ucp.getCourse() == course) {
                return ucp.getPermission();
            }
        }
        return Permission.RESTRICTED;
    }

    /**
     * Authenticates user based on Exam
     *
     * @param user   - User to authenticate
     * @param examId - Exam ID to check
     * @return -  NOUSER if user is null,
     *            WRITE if user is the owner of the exam or an admin,
     *            READ if he has access to one of the exam courses,
     *            RESTRICTED otherwise
     */
    public Permission authenticateExam(User user, Integer examId) {
        if (user == null) return Permission.NOUSER;
        if (user.isAdmin()) return Permission.WRITE;
        Exam exam;
        try {
            exam = getExam(examId);
            if (exam.getOwner().equals(user)) return Permission.WRITE;
            for (UserCoursePermission ucp : user.getCoursePermissions()) {
                if (ucp.getCourse().getExams().contains(exam)) {
                    return ucp.getPermission();
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Permission.RESTRICTED;
        }
        return Permission.RESTRICTED;
    }

    /**
     * Authenticates user based on Question
     *
     * @param user       - User to authenticate
     * @param questionId - Question ID to check
     * @return -  NOUSER if user is null,
     *            WRITE if user is the owner of the question, an Admin, or has WRITE access to the question's exam,
     *            READ if he has access to one of the question courses,
     *            RESTRICTED otherwise
     */
    public Permission authenticateQuestion(User user, Integer questionId) {
        if (user == null) return Permission.NOUSER;
        if (user.isAdmin()) return Permission.WRITE;
        Question question;
        try {
            question = getQuestion(questionId);
            if (question.getOwner().equals(user)) return Permission.WRITE;
            if (question.getExam() != null) {
                if (authenticateExam(user, question.getExam().getExamId()) == Permission.WRITE) return Permission.WRITE;
            }

            for (UserCoursePermission ucp : user.getCoursePermissions()) {
                if (ucp.getCourse().getQuestions().contains(question)) {
                    return ucp.getPermission();
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return Permission.RESTRICTED;
    }

}
