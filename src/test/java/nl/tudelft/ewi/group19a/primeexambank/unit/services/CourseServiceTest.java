package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.CourseService;
import nl.tudelft.ewi.group19a.primeexambank.services.TagService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private TagService tagService;

    @InjectMocks
    private CourseService courseService;

    @Test
    public void findCourseByIdReturnsNull() {
        when(courseRepository.findById(anyString())).thenReturn(Optional.empty());

        Course result = courseService.findCourseById("CSE1200");
        assertNull(result);
    }

    @Test
    public void findCourseByIdReturnsCourse() {
        Course course = new Course("CSE1200", List.of(), List.of(), List.of());

        when(courseRepository.findById(course.getCourseId())).thenReturn(Optional.of(course));

        Course result = courseService.findCourseById(course.getCourseId());

        assertEquals(course, result);
    }

    @Test
    public void findAllCoursesTest() {
        Course course = new Course("CSE1200", List.of(), List.of(), List.of());
        Course course2 = new Course("CSE1300", List.of(), List.of(), List.of());

        List<Course> allCourses = List.of(course, course2);

        when(courseRepository.findAll()).thenReturn(List.of(course, course2));

        List<Course> result = courseService.findAllCourses();
        assertEquals(allCourses, result);
    }

    @Test
    public void updateQuestionCoursesTest() {
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, null, List.of());

        String courseId = "CSE1200";
        Course course = new Course(courseId, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of(q1)));
        Course course2 = new Course("CSE1300", new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of()));

        when(courseRepository.findAll()).thenReturn(new ArrayList<>(List.of(course, course2)));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(courseRepository.findById(course2.getCourseId())).thenReturn(Optional.of(course2));

        courseService.updateQuestionCourses(q1, List.of(course.getCourseId(), course2.getCourseId()));

        verify(courseRepository, times(2)).save(any(Course.class));
    }

    @Test
    public void newQuestionCoursesTest() {
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, null, List.of());

        String courseId = "CSE1200";
        Course course = new Course(courseId, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of()));
        Course course2 = new Course("CSE1300", new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of()));

        List<Course> courses = List.of(course, course2);

        courseService.newQuestionCourses(q1, courses);

        verify(courseRepository, times(2)).save(any(Course.class));

        assertEquals(1, course.getQuestions().size());
        assertEquals(1, course2.getQuestions().size());
    }

    @Test
    public void removeCoursesTest() {
        Question q1 = new Question(LocalDateTime.now(), LocalDateTime.now(), "English Description",
                "English Answer", "Dutch Description", "Dutch Answer",
                QuestionType.MCQ, null, List.of());
        String courseId = "CSE1200";
        Course course = new Course(courseId, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of()));
        Course course2 = new Course("CSE1300", new ArrayList<>(), new ArrayList<>(), new ArrayList<>(List.of()));

        course.addQuestion(q1);
        course2.addQuestion(q1);

        courseService.removeQuestionFromCourses(q1, List.of(course));
        assertTrue(course2.getQuestions().contains(q1));
        assertFalse(course.getQuestions().contains(q1));
    }
}
