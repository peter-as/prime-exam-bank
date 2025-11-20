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
@Table(name = "course")
public class Course {

    @Id
    @Column(name = "course_Id")
    private String courseId;


    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<UserCoursePermission> userPermissions;


    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "course_id")
    @OrderColumn(name = "exam_order_course")
    private List<Exam> exams;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "course_question",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "question_id")
    )
    @OrderColumn(name = "question_order_course")
    private List<Question> questions;

    @ManyToMany
    @JoinTable(
            name = "course_tag",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @OrderColumn(name = "tag_order_course")
    private List<Tag> tags;

    /**
     * Default constructor for Course class.
     */
    protected Course() {}

    /**
     * Constructs a Course object with specified courseId,
     * list of participants, list of exams, and list of tags.
     *
     * @param courseId      the course ID of the course
     * @param exams         the list of exams in this course
     * @param tags          the list of tags for this course
     */
    public Course(String courseId, List<Exam> exams, List<Tag> tags, List<Question> questions) {
        this.courseId = courseId;
        this.exams = exams;
        this.tags = tags;
        this.userPermissions = new ArrayList<UserCoursePermission>();
        if (questions == null) this.questions = new ArrayList<Question>();
        else {
            this.questions = new ArrayList<Question>(questions);
        }
    }

    /**
     * Retrieves the course ID for this course
     *
     * @return the course ID of this course
     */
    public String getCourseId() {
        return courseId;
    }

    public List<UserCoursePermission> getUserPermissions() {
        return userPermissions;
    }


    /**
     * Retrieves a list of users/participants that are part of this course
     *
     * @return the list of participants in this course
     */
    public List<User> getParticipants() {
        List<User> users = new ArrayList<>();
        for (UserCoursePermission userCoursePermission : userPermissions) {
            User user = userCoursePermission.getUser();
            if (!users.contains(user)) users.add(user);
        }
        return users;
    }


    /**
     * Retrieves a list of exams that are in this course
     *
     * @return the list of exams in this course
     */
    public List<Exam> getExams() {
        return exams;
    }

    /**
     * Sets a new list of exams for this course
     *
     * @param exams the new list of exams
     */
    public void setExams(List<Exam> exams) {
        this.exams = exams;
    }

    /**
     * Adds an exam to the list of exams for this course
     *
     * @param exam the new exam to be added
     *
     * @return true if successfully added, false otherwise
     */
    public boolean addExam(Exam exam) {
        if (exam == null) return false;
        if (!exams.contains(exam)) {
            exams.add(exam);
            return true;
        }
        return false;
    }

    /**
     * Removes a specified exam from the list of exams in this course
     *
     * @param exam the exam to be removed
     *
     * @return true of successfully removed, false otherwise
     */
    public boolean removeExam(Exam exam) {
        if (exam == null) return false;
        return exams.remove(exam);
    }

    /**
     * Retrieves a list of tags for this course
     *
     * @return the list of tags for this course
     */
    public List<Tag> getTags() {
        return tags;
    }

    /**
     * Sets a new list of tags for this course
     *
     * @param tags the new list of tags
     */
    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

    /**
     * Adds a new tag to the list of tags for this course
     *
     * @param tag the new tag to be added
     *
     * @return true if successfully added, false otherwise
     */
    public boolean addTag(Tag tag) {
        if (tag == null) return false;
        if (!tags.contains(tag)) {
            tags.add(tag);
            return true;
        }
        return false;
    }

    /**
     * Removes a specified tag from the list of tags for this course
     *
     * @param tag the tag to be removed
     *
     * @return true if successfully removed, false otherwise
     */
    public boolean removeTag(Tag tag) {
        if (tag == null) return false;
        return tags.remove(tag);
    }

    /**
     * Gives the list of question in the course
     *
     * @return the list of courses
     *
     */
    public List<Question> getQuestions() {
        return questions;
    }

    /**
     * Adds a question to the course
     *
     * @param q the question to add
     *
     * @return true if it was successful
     */
    public boolean addQuestion(Question q) {
        if (q == null) return false;
        if (!questions.contains(q)) {
            questions.add(q);
            return true;
        }
        return false;
    }

    /**
     * Removes a question from the course
     *
     * @param q the question to remove
     *
     * @return true if it was successful
     */
    public boolean removeQuestion(Question q) {
        if (q == null) return false;
        return questions.remove(q);
    }

    /**
     * Checks if course has a question
     *
     * @param question the question
     * @return if the course has it
     */
    public boolean hasQuestion(Question question) {
        return this.questions.contains(question);
    }

    /**
     * Equals method to determine if two courses are the same
     *
     * @param o the other course to compare to
     *
     * @return true if both courses are equal, false otherwise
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
        Course course = (Course) o;
        return getCourseId() != null && Objects.equals(getCourseId(), course.getCourseId());
    }

    /**
     * Computes a hash value for this course
     *
     * @return the hash value for this course
     */
    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    /**
     * ToString method for this course
     *
     * @return a String for this course
     */
    @Override
    public String toString() {
        return "Course{" +
                "courseId='" + courseId + '\'' +
                ", userPermissions=" + userPermissions +
                ", exams=" + exams +
                ", tags=" + tags +
                '}';
    }

    /**
     * Adds a user permission to the list of permissions
     *
     * @param newPermission - New permission to add
     * @return - True if added successfully, False otherwise
     */
    public boolean addUserPermission(UserCoursePermission newPermission) {
        return userPermissions.add(newPermission);
    }

    /**
     * Removes a user permission from the list of permissions
     *
     * @param permission - Permission to remove
     * @return - True is removed successfully, False otherwise
     */
    public boolean removePermission(UserCoursePermission permission) {
        return userPermissions.remove(permission);
    }

    /**
     * Removes a user permission from the list of permissions based on given user
     *
     * @param user - User to remove permissions for
     * @return True if removed successfully, False otherwise
     */
    public boolean removePermissionByUser(User user) {
        for (int i = 0; i < userPermissions.size(); i++) {
            if (userPermissions.get(i).getUser().equals(user)) {
                userPermissions.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Sets a course permission for this course, given user with given permission. Updates if it exists,
     * Creates new Permission if it doesn't
     *
     * @param user - User to set course Permission for
     * @param permission - Permission to set to
     * @return - True if set successfully, False otherwise
     */
    public boolean setCoursePermission(User user, Permission permission) {
        if (user == null) return false;

        for (UserCoursePermission permissions : userPermissions) {
            if (permissions.getUser() == user) {
                permissions.setPermission(permission);
                return true;
            }
        }

        UserCoursePermission newPermission = new UserCoursePermission();
        newPermission.setCourse(this);
        newPermission.setUser(user);
        newPermission.setPermission(permission);

        UserCourseId id = new UserCourseId(user.getEmail(), this.getCourseId());
        newPermission.setId(id);

        return userPermissions.add(newPermission);
    }
}
