package nl.tudelft.ewi.group19a.primeexambank.services;

import nl.tudelft.ewi.group19a.primeexambank.models.Course;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final TagService tagService;

    public CourseService(CourseRepository courseRepository, TagService tagService) {
        this.courseRepository = courseRepository;
        this.tagService = tagService;
    }

    /**
     * Gives a course from the database given an id
     *
     * @param id the id of the course
     *
     * @return the course, or null if it doesn't exist
     */
    public Course findCourseById(String id) {
        return courseRepository.findById(id).orElse(null);
    }

    /**
     * Returns all courses from the database
     *
     * @return List of all courses
     */
    public List<Course> findAllCourses() {
        return courseRepository.findAll();
    }


    /**
     * Changes the courses that a question is in
     *
     * @param question the question
     * @param courseIDs the IDs of the courses for the question to be in
     */
    public void updateQuestionCourses(Question question, List<String> courseIDs) {
        List<Course> realCourses = courseIDs.stream().map(this::findCourseById).filter(Objects::nonNull).toList();
        List<Course> courseToRemove = findAllCourses();
        courseToRemove.removeAll(realCourses);
        removeQuestionFromCourses(question, courseToRemove);
        for (Course course : realCourses) {
            course.addQuestion(question);
            courseRepository.save(course);
        }
    }

    /**
     * Adds a question to a list of courses
     *
     * @param question the question
     * @param courses the courses to add to
     */
    public void newQuestionCourses(Question question, List<Course> courses) {
        for (Course c : courses) {
            c.addQuestion(question);

            courseRepository.save(c);
        }
    }

    /**
     * Removes a question from every course
     *
     * @param question the question to remove
     */
    public void removeQuestionFromCourses(Question question, List<Course> courses) {
        for (Course c : courses) {
            c.removeQuestion(question);
            tagService.checkCourseTags(c);
        }
    }
}
