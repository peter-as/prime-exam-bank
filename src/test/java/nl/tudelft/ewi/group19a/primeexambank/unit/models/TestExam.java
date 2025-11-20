package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public class TestExam extends Exam {
    public TestExam() {
        super();
    }

    public TestExam(LocalDateTime creationDate, LocalDateTime editDate, String title, List<Tag> tags) {
        super(creationDate, editDate, title, tags);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Exam exam = (Exam) o;
        return getExamId() == exam.getExamId() && Objects.equals(getOwner(), exam.getOwner()) &&
                Objects.equals(getCreationDate(), exam.getCreationDate()) &&
                Objects.equals(getEditDate(), exam.getEditDate()) &&
                Objects.equals(getTitle(), exam.getTitle()) &&
                Objects.equals(getQuestions(), exam.getQuestions()) &&
                Objects.equals(getTags(), exam.getTags());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getExamId(), getOwner(), getCreationDate(),
                getEditDate(), getTitle(), getQuestions(), getTags());
    }

}
