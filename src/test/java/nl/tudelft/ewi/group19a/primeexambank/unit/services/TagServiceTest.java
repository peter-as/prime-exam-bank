package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.TagRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.TagService;
import nl.tudelft.ewi.group19a.primeexambank.unit.models.TestQuestion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TagServiceTest {

    @Mock
    private TagRepository tagRepository;

    @Mock
    private UserRepository userRepository;
    @Mock
    private CourseRepository courseRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private TagService tagService;

    @Test
    public void getExamTagsFromUserReturnsNull() {
        when(userRepository.findById(anyString())).thenReturn(Optional.empty());

        User user = new User("email", "First Name", false, List.of(), List.of(), List.of());
        assertNull(tagService.getExamTagsFromUser(user));
    }

    @Test
    public void getExamTagsFromAdmin() {
        User user = new User("email", "First Name", true, List.of(), List.of(), List.of());
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");

        when(userRepository.findById(user.getEmail())).thenReturn(Optional.of(user));
        when(tagRepository.findExamTags()).thenReturn(List.of(tag1, tag2));

        List<Tag> result = tagService.getExamTagsFromUser(user);

        assertEquals(List.of(tag1, tag2), result);
    }

    @Test
    public void getExamsFromUserReturnsExamTagsFromUser() {
        User user = new User("email", "First Name", false, List.of(), List.of(), List.of());
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");

        when(userRepository.findById(user.getEmail())).thenReturn(Optional.of(user));
        when(tagRepository.findExamTagsFromUser(user)).thenReturn(List.of(tag1, tag2));

        List<Tag> result = tagService.getExamTagsFromUser(user);

        assertEquals(List.of(tag1, tag2), result);
    }

    @Test
    public void getQuestionTagsFromUserReturnsNull() {
        User user = new User("email", "First Name", false, List.of(), List.of(), List.of());

        when(userRepository.findById(user.getEmail())).thenReturn(Optional.empty());

        List<Tag> result = tagService.getQuestionTagsFromUser(user);

        assertNull(result);
    }

    @Test
    public void getQuestionTagsFromAdmin() {
        User user = new User("email", "First Name", true, List.of(), List.of(), List.of());
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");

        when(userRepository.findById(user.getEmail())).thenReturn(Optional.of(user));
        when(tagRepository.findQuestionTags()).thenReturn(List.of(tag1, tag2));

        List<Tag> result = tagService.getQuestionTagsFromUser(user);

        assertEquals(List.of(tag1, tag2), result);
    }

    @Test
    public void getQuestionTagsFromUserReturnsQuestionTagsFromUser() {
        User user = new User("email", "First Name", false, List.of(), List.of(), List.of());
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("daisy", "adce12");

        when(userRepository.findById(user.getEmail())).thenReturn(Optional.of(user));
        when(tagRepository.findQuestionTagsFromUser(user)).thenReturn(List.of(tag1, tag2));

        List<Tag> result = tagService.getQuestionTagsFromUser(user);

        assertEquals(List.of(tag1, tag2), result);
    }

    @Test
    public void checkCourseTags() {
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                null, List.of());
        Course c1 = new Course("CSE2000", List.of(), new ArrayList<>(List.of(tag1)), List.of(q1));
        c1.addQuestion(q1);
        when(tagRepository.findCourseQuestionTags(Mockito.any())).thenReturn(new ArrayList<>());
        when(courseRepository.save(c1)).thenReturn(c1);
        tagService.checkCourseTags(c1);
        assertEquals(c1.getTags(), List.of());
    }

    @Test
    public void updateTagsTest() {
        Tag tag1 = new Tag("CSE2000", "fac4ed");
        Tag tag2 = new Tag("CSE1200", "aea3ce");
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>(List.of(tag1)));
        Course c1 = new Course("CSE2000", List.of(), new ArrayList<>(List.of(tag1)), List.of(q1));
        when(tagRepository.findByName("CSE1200")).thenReturn(Optional.of(tag2));

        when(questionRepository.save(q1)).thenReturn(q1);
        when(courseRepository.save(c1)).thenReturn(c1);
        when(courseRepository.findByQuestionId(0)).thenReturn(List.of(c1));

        tagService.updateQuestionTags(q1, new ArrayList<>(List.of("CSE1200")));
        assertEquals(q1.getTags(), List.of(tag2));
        assertEquals(c1.getTags(), List.of(tag2));

    }

    @Test
    public void updateTagsTestNew() {
        Question q1 = new TestQuestion(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer", QuestionType.MCQ,
                null, new ArrayList<>());
        Course c1 = new Course("CSE1200", List.of(), new ArrayList<>(), List.of(q1));
        when(tagRepository.findByName("CSE1200")).thenReturn(Optional.empty());
        when(questionRepository.save(q1)).thenReturn(q1);
        when(courseRepository.save(c1)).thenReturn(c1);
        when(courseRepository.findByQuestionId(0)).thenReturn(List.of(c1));

        tagService.updateQuestionTags(q1, new ArrayList<>(List.of("CSE1200")));
        assertEquals(c1.getTags().get(0).getName(), "CSE1200");
        assertEquals(q1.getTags().get(0).getName(), "CSE1200");

    }
}
