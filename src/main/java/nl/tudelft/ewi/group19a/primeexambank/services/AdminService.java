package nl.tudelft.ewi.group19a.primeexambank.services;

import jakarta.transaction.Transactional;
import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.ExamRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    CourseRepository courseRepo;
    UserRepository userRepo;
    QuestionRepository questionRepo;
    ExamRepository examRepo;

    public AdminService(CourseRepository courseRepo, UserRepository userRepo, QuestionRepository questionRepo,
                        ExamRepository examRepo) {
        this.courseRepo = courseRepo;
        this.userRepo = userRepo;
        this.questionRepo = questionRepo;
        this.examRepo = examRepo;
    }

    /**
     * Getter for all courses in the system
     *
     * @return - a list of Courses that are in the database
     */
    public List<Course> getAllCourses() {
        return courseRepo.findAll();
    }

    /**
     * Getter for all users in the system
     *
     * @return - a list of User that are in the database
     */
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    /**
     * Deletes a user from the database and passes the ownership of questions and exams to another user
     *
     * @param emailDelete - email of the user to delete
     * @param toStay - user who takes over
     * @return - True if completed correctly, False otherwise
     */
    @Transactional
    public boolean deleteUserAndTakeOver(String emailDelete, User toStay) {
        Optional<User> toDeleteOpt = userRepo.findById(emailDelete);
        if (toDeleteOpt.isPresent() && toStay != null) {
            User toDelete = toDeleteOpt.get();

            List<Question> questionsToSave = new ArrayList<>();
            List<Question> questions = new ArrayList<>(toDelete.getQuestions());
            for (Question question : questions) {
                question.setOwner(toStay);
                questionsToSave.add(question);
            }

            List<Exam> examsToSave = new ArrayList<>();
            List<Exam> exams = new ArrayList<>(toDelete.getExams());
            for (Exam exam : exams) {
                exam.setOwner(toStay);
                examsToSave.add(exam);
            }

            questionRepo.saveAll(questionsToSave);
            examRepo.saveAll(examsToSave);

            userRepo.delete(toDelete);
            userRepo.save(toStay);
            return true;
        }
        return false;
    }

    /**
     * Removes user from a course
     *
     * @param courseId - Course to remove user from
     * @param email - Email of the user to remove
     * @return - True if removed successfully, False otherwise
     */
    @Transactional
    public boolean removeUserFromCourse(String courseId, String email) {
        Optional<User> userOpt = userRepo.findById(email);
        Optional<Course> courseOtp = courseRepo.findById(courseId);
        if (userOpt.isPresent() && courseOtp.isPresent()) {
            User user = userOpt.get();
            Course course = courseOtp.get();
            course.removePermissionByUser(user);
            user.removeCourse(course);
            courseRepo.save(course);
            userRepo.save(user);
            return true;
        }
        return false;
    }

     /**
     * Creates a new user and adds it to the database
      *
     * @param email - Email of the new user
     * @param name - Name of the new user
     * @param isAdmin - Boolean indicating whether the user is an admin or not
     * @return - The created user if new one added
     * @throws RuntimeException - In case user already exists
     */
    public User createNewUser(String email, String name, boolean isAdmin) throws RuntimeException {
        Optional<User> userOpt = userRepo.findById(email);
        if (userOpt.isPresent()) {
            throw new RuntimeException("User already exists!");
        }
        User user = new User(email, name, isAdmin, List.of(), List.of(), List.of());
        userRepo.save(user);
        return user;
    }

    /**
     * Updates the name and isAdmin fields for a given user
     *
     * @param email - Email of the user to update
     * @param name - The new name
     * @param isAdmin - Boolean indicating whether the user should be an admin or not
     * @return - The updated User
     * @throws RuntimeException - In case the user doesn't exist
     */
    public User updateUser(String email, String name, boolean isAdmin) throws RuntimeException {
        Optional<User> userOpt = userRepo.findById(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setName(name);
            user.setAdmin(isAdmin);
            userRepo.save(user);
            return user;
        }
        throw new RuntimeException("User doesn't exist!");
    }

    /**
     * Creates a new course and adds it to the database
     *
     * @param courseId - Course id of the new course
     * @return - The created course object
     * @throws RuntimeException - In case the course already exists
     */

    public Course createCourse(String courseId) throws RuntimeException {
        Optional<Course> courseOpt = courseRepo.findById(courseId);
        if (courseOpt.isPresent()) {
            throw new RuntimeException("Course already exists!");
        }
        Course course = new Course(courseId, List.of(), List.of(), List.of());
        courseRepo.save(course);
        return course;
    }

    /**
     * Updates or creates user's permissions for a given course
     *
     * @param email - User's email to change permissions for
     * @param courseId - Course id to change permissions for
     * @param newPermission - New permission to set to
     * @return - The updated user
     */
    public User setUserPermission(String email, String courseId, Permission newPermission) {
        Optional<User> userOpt = userRepo.findById(email);
        Optional<Course> courseOpt = courseRepo.findById(courseId);
        if (userOpt.isEmpty()) throw new RuntimeException("User doesn't exists!");
        if (courseOpt.isEmpty()) throw new RuntimeException("Course doesn't exists!");

        User user = userOpt.get();
        Course course = courseOpt.get();

        user.setCoursePermission(course, newPermission);
        // course.setCoursePermission(user, newPermission);

        userRepo.save(user);
        courseRepo.save(course);
        return user;
    }

}
