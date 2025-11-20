package nl.tudelft.ewi.group19a.primeexambank.models;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import jakarta.persistence.*;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.hibernate.proxy.HibernateProxy;

import java.util.*;

@JsonIdentityInfo(
        generator = ObjectIdGenerators.PropertyGenerator.class,
        property  = "id"
)
@Entity
@Table(name = "users")
public class User {

    @Id
    @Column(name = "email")
    private String email;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "admin")
    private boolean admin;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserCoursePermission> coursePermissions = new ArrayList<>();

    @OneToMany(mappedBy = "owner", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Exam> exams;

    @OneToMany(mappedBy = "owner", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Question> questions;

    @ManyToMany
    @JoinTable(
            name = "user_favourited_exam",
            joinColumns = @JoinColumn(name = "user_email"),
            inverseJoinColumns = @JoinColumn(name = "exam_id")
    )
    private List<Exam> favouriteExams;

    @ManyToMany
    @JoinTable(
            name = "user_favourited_question",
            joinColumns = @JoinColumn(name = "user_email"),
            inverseJoinColumns = @JoinColumn(name = "question_id")
    )
    private List<Question> favouriteQuestions;


    /**
     * Default constructor of the User class
     */
    protected User() {}

    /**
     * Constructs a User object with specified email, name, admin rights, courses, exams, questions,
     * favourite exams, and favourite questions
     *
     * @param email                 the email of the user, it's used as an ID
     * @param name                  the name of the user
     * @param admin                 a flag to indicate if the user's an admin or not
     * @param courses               the list of courses the user's part of. If used then all courses will READ only
     * @param favouriteExams        the list of exams that have been favourite by the user
     * @param favouriteQuestions    the list of questions that have been favourite by the user
     */
    public User(String email, String name, boolean admin, List<Course> courses,
                List<Exam> favouriteExams, List<Question> favouriteQuestions)  {
        this.email = email;
        this.name = name;
        this.admin = admin;
        this.coursePermissions = new ArrayList<UserCoursePermission>();
        if (courses != null) {
            for (Course course : courses) {
                addCourse(course);
            }
        }
        if (favouriteExams == null) this.favouriteExams = new ArrayList<Exam>();
        else {
            this.favouriteExams = new ArrayList<Exam>(favouriteExams);
        }
        if (favouriteQuestions == null) this.favouriteQuestions = new ArrayList<Question>();
        else {
            this.favouriteQuestions = new ArrayList<Question>(favouriteQuestions);
        }
        this.exams = new ArrayList<Exam>();
        this.questions = new ArrayList<Question>();
    }


    /**
     * Retrieves the email of the user
     *
     * @return the email of the user
     */
    public String getEmail() {
        return email;
    }

    /**
     * Retrieves the name of the user
     *
     * @return the name of the user
     */
    public String getName() {
        return name;
    }

    /**
     * Determines if the user's an admin or not
     *
     * @return true if the user's an admin, false otherwise
     */
    public boolean isAdmin() {
        return admin;
    }

    /**
     * Retrieves a list of courses the user's part of
     *
     * @return a copy of the list of courses
     */
    public List<Course> getCourses() {
        List<Course> courses = new ArrayList<>();
        for (UserCoursePermission permission : coursePermissions) {
            courses.add(permission.getCourse());
        }
        return courses;
    }

    /**
     * Retrieves a list of exams created by the user
     *
     * @return the list of exams created by the user
     */
    public List<Exam> getExams() {
        return exams;
    }

    /**
     * Retrieves a list of questions created by the user
     *
     * @return the list of questions created by the user
     */
    public List<Question> getQuestions() {
        return questions;
    }

    /**
     * Retrieves a list of favourited exams by the user
     *
     * @return the list of favourited exams
     */
    public List<Exam> getFavouriteExams() {
        return favouriteExams;
    }

    /**
     * Retrieves a list of favourited questions by the user
     *
     * @return the list of questions favourited by the user
     */
    public List<Question> getFavouriteQuestions() {
        return favouriteQuestions;
    }

    /**
     * Sets the email of the user
     *
     * @param email the new email of the user
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Sets the name of the user
     *
     * @param name the new name of the user
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the flag of admin for the user
     *
     * @param admin true if admin, false otherwise
     */
    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    /**
     * Adds a course to the user's list of courses with READ access
     * Ensures synchronization between courses and user
     *
     * @param course the new course to be added
     *
     * @return true if added successfully, false otherwise
     */
    public boolean addCourse(Course course) {
        if (course == null) return false;
        UserCoursePermission newPermission = new UserCoursePermission();
        newPermission.setCourse(course);
        newPermission.setUser(this);
        newPermission.setPermission(Permission.READ);

        if (coursePermissions.contains(newPermission)) {
            return false;
        }
        if (!course.addUserPermission(newPermission)) return false;
        return coursePermissions.add(newPermission);
    }

    /**
     * Sets a course permission for this user, given course and the permission. Updates if it exists,
     * Creates new Permission if it doesn't
     *
     * @param course - Course to set user permission for
     * @param permission - Permission to set to
     * @return - True if set successfully, False otherwise
     */
    public boolean setCoursePermission(Course course, Permission permission) {
        if (course == null) return false;

        for (UserCoursePermission permissions : coursePermissions) {
            if (permissions.getCourse() == course) {
                permissions.setPermission(permission);
                return true;
            }
        }

        UserCoursePermission newPermission = new UserCoursePermission();
        newPermission.setCourse(course);
        newPermission.setUser(this);
        newPermission.setPermission(permission);

        UserCourseId id = new UserCourseId(this.getEmail(), course.getCourseId());
        newPermission.setId(id);

        return coursePermissions.add(newPermission);
    }


    public List<UserCoursePermission> getCoursePermissions() {
        return coursePermissions;
    }


    /**
     * Removes a specified course from the list of courses
     * Ensures synchronization between courses and user
     *
     * @param course the course to be removed
     *
     * @return true if successfully removed, false otherwise
     */
    public boolean removeCourse(Course course) {
        if (course == null) return false;
        for (UserCoursePermission permission : coursePermissions) {
            if (permission.getCourse().equals(course)) {
                coursePermissions.remove(permission);
                course.removePermission(permission);
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a new exam to the list of exams created by the user.
     * Synchronization between users and courses happens on the course side. Do NOT call this method!
     *
     * @param exam the new exam to be added
     *
     * @return true if successfully added, false otherwise
     */
    boolean addExam(Exam exam) {
        return exams.add(exam);
    }

    /**
     * Removes the specified exam from the list of exams.
     * Synchronization between users and courses happens on the course side. Do NOT call this method!
     *
     * @param exam the exam to be removed from the list
     *
     * @return true if successfully removed, false otherwise
     */
    boolean removeExam(Exam exam) {
        return exams.remove(exam);
    }

    /**
     * Adds a question to the list of questions
     * Synchronization between user and questions happens on the question side. Do NOT call this method!
     *
     * @param question the question to be added
     *
     * @return true if successfully added, false otherwise
     */
    boolean addQuestion(Question question) {
        return questions.add(question);
    }

    /**
     * Removes specified question from the list of questions.
     * Synchronization between user and questions happens on the question side. Do NOT call this method!
     *
     * @param question the question to be removed
     *
     * @return true if removed successfully, false otherwise
     */
    boolean removeQuestion(Question question) {
        return questions.remove(question);
    }

    /**
     * Sets a list of favourite exams for this user
     *
     * @param favouriteExams the new list of favourite exams
     */
    public void setFavouriteExams(List<Exam> favouriteExams) {
        this.favouriteExams = favouriteExams;
    }

    /**
     * Adds a favourited exam to the list of favourite exams
     *
     * @param exam the new favourited exam to be added
     *
     * @return true if successfully added, false otherwise
     */
    public boolean addFavouriteExam(Exam exam) {
        if (exam == null) return false;
        if (!favouriteExams.contains(exam)) {
            favouriteExams.add(exam);
            return true;
        }
        return false;
    }

    /**
     * Removes a specified exam from the list of favourited exams for this user
     *
     * @param exam the exam that has been unfavourited
     *
     * @return true if successfully removed, false otherwise
     */
    public boolean removeFavouriteExam(Exam exam) {
        if (exam == null) return false;
        return favouriteExams.remove(exam);
    }

    /**
     * Sets a list of favourite questions for this user
     *
     * @param favouriteQuestions the new list of favourited questions
     */
    public void setFavouriteQuestions(List<Question> favouriteQuestions) {
        this.favouriteQuestions = favouriteQuestions;
    }

    /**
     * Adds a new favourited question to the list of favourite questions
     *
     * @param question the new favourited question to be added
     *
     * @return true if successfully added, false otherwise
     */
    public boolean addFavouriteQuestion(Question question) {
        if (question == null) return false;
        if (!favouriteQuestions.contains(question)) {
            favouriteQuestions.add(question);
            return true;
        }
        return false;
    }

    /**
     * Removes a specified question from the list of favourite questions
     *
     * @param question the question that has been unfavourited
     *
     * @return true if successfully removed, false otherwise
     */
    public boolean removeFavouriteQuestion(Question question) {
        if (question == null) return false;
        return favouriteQuestions.remove(question);
    }

    /**
     * Equals method to determine whether two users are the same
     *
     * @param o the other user to be compared to
     *
     * @return true if they're the same user, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        Class<?> ooEffectiveClass = o instanceof HibernateProxy ? ((HibernateProxy) o)
                .getHibernateLazyInitializer().getPersistentClass() : o.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this)
                .getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != ooEffectiveClass) return false;
        User user = (User) o;
        return getEmail() != null && Objects.equals(getEmail(), user.getEmail());
    }

    /**
     * Generates a hash value of this user
     *
     * @return the hash value of this user
     */
    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    /**
     * Generates a string of this user
     *
     * @return string value of this user
     */
    @Override
    public String toString() {
        return "User{" +
                "email='" + email + '\'' +
                ", name='" + name + '\'' +
                ", admin=" + admin +
                ", coursesCount=" + coursePermissions.size() +
                ", examsCount=" + exams.size() +
                ", questionsCount=" + questions.size() +
                ", favouriteExamsCount=" + favouriteExams.size() +
                ", favouriteQuestionsCount=" + favouriteQuestions.size() +
                '}';
    }

}
