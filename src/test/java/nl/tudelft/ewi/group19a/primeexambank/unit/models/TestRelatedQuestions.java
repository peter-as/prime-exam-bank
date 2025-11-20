package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import java.util.Objects;

public class TestRelatedQuestions extends RelatedQuestions {

    public TestRelatedQuestions() {
        super();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RelatedQuestions that = (RelatedQuestions) o;
        return getId() == that.getId() && Objects.equals(getQuestionGroup(), that.getQuestionGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getQuestionGroup());
    }
}
