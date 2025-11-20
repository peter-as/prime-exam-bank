package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import java.util.List;
import java.util.Objects;

public class TestCourse extends Course {


    public TestCourse(String courseId, List<Exam> exams, List<Tag> tags, List<Question> questions) {
        super(courseId, exams, tags, questions);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(this.getCourseId(), course.getCourseId())
                && Objects.equals(getUserPermissions(), course.getUserPermissions())
                && Objects.equals(getExams(), course.getExams()) && Objects.equals(getTags(), course.getTags())
                && Objects.equals(getQuestions(), course.getQuestions());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getCourseId(), getParticipants(), getExams(), getTags(), getQuestions());
    }
}
