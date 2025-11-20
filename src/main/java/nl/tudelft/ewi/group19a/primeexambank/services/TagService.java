package nl.tudelft.ewi.group19a.primeexambank.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.TagRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class TagService {

    private final TagRepository tagRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final CourseRepository courseRepository;

    public TagService(TagRepository tagRepository, UserRepository userRepository,
                      QuestionRepository questionRepository, CourseRepository courseRepository) {
        this.tagRepository = tagRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.courseRepository = courseRepository;
    }

    /**
     * Retrieves a list of tags from exams the given user has access to.
     *
     * @param user the user for whom the exam tags are to be retrieved
     * @return a list of tags related to the user's exams, or null if the user is not found
     */
    public List<Tag> getExamTagsFromUser(User user) {
        Optional<User> userOpt = userRepository.findById(user.getEmail());
        if (userOpt.isEmpty()) return null;
        User retrievedUser = userOpt.get();

        if (user.isAdmin()) return tagRepository.findExamTags();
        return tagRepository.findExamTagsFromUser(retrievedUser);
    }

    /**
     * Retrieves a list of tags from questions the given user has access to.
     *
     * @param user the user whose question tags are to be retrieved
     * @return a list of tags for the user's questions, or null if the user is not found
     */
    public List<Tag> getQuestionTagsFromUser(User user) {
        Optional<User> userOpt = userRepository.findById(user.getEmail());
        if (userOpt.isEmpty()) return null;
        User retrievedUser = userOpt.get();

        if (user.isAdmin()) return tagRepository.findQuestionTags();
        return tagRepository.findQuestionTagsFromUser(retrievedUser);
    }

    /**
     * Checks if tag with name exists in database, if no it creates it
     *
     * @param name the name of the tag
     * @return the tag itself
     */
    private Tag findTag(String name) {
        Optional<Tag> tagOpt = tagRepository.findByName(name);
        if (tagOpt.isEmpty()) {
            Random random = new Random();
            Tag realTag = new Tag(name, String.format("%06x", random.nextInt(0xffffff + 1)));
            tagRepository.save(realTag);
            return realTag;
        } else {
            return tagOpt.get();
        }
    }

    /**
     * Removes select tags from the question and courses
     *
     * @param question the question
     * @param tags the list of tags to remove
     * @param courses the list of courses
     */
    private void removeTags(Question question, List<Tag> tags, List<Course> courses) {
        for (Tag t : tags) {
            question.removeTag(t);
        }
        questionRepository.save(question);
        for (Course c : courses) {
            for (Tag t : tags) {
                if (!tagRepository.findCourseQuestionTags(c.getCourseId()).contains(t)) {
                    c.removeTag(t);
                }
            }
            courseRepository.save(c);
        }
    }

    /**
     * Adds a list of tags to a question and list of courses
     *
     * @param question the question
     * @param tags the list of tags to add
     * @param courses the list of courses
     */
    private void addTags(Question question, List<Tag> tags, List<Course> courses) {
        for (Tag t : tags) {
            question.addTag(t);
        }
        questionRepository.save(question);

        for (Course c : courses) {
            for (Tag t : question.getTags()) {
                c.addTag(t);
            }
            courseRepository.save(c);
        }
    }

    /**
     * Takes a question and a list of tags, and sets the question's tags to those tags
     * Also goes through every course related to the question to make sure it has the right tags
     *
     * @param question the question
     * @param tags the list of tags
     */
    public void updateQuestionTags(Question question, List<String> tags) {
        List<Course> courses = courseRepository.findByQuestionId(question.getQuestionId());
        List<Tag> trueTags = tags.stream().map(this::findTag).toList();

        List<Tag> oldTags = new ArrayList<>(question.getTags());
        oldTags.removeAll(trueTags);
        removeTags(question, oldTags, courses);

        List<Tag> newTags = new ArrayList<>(trueTags);
        newTags.removeAll(question.getTags());
        addTags(question, newTags, courses);
    }

    /**
     * For every tag of a course it checks if they are legal (there is a question that also has that course)
     * if no, it removes it
     *
     * @param course the course to check
     */
    public void checkCourseTags(Course course) {
        List<Tag> tags = tagRepository.findCourseQuestionTags(course.getCourseId());
        List<Tag> missingTags = new ArrayList<>(course.getTags());
        missingTags.removeAll(tags);
        for (Tag t : missingTags) {
            course.removeTag(t);
        }
        courseRepository.save(course);
    }

}