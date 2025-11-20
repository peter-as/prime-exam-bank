package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import java.util.List;
import java.util.Objects;

public class TestStatistics extends Statistics {

    public TestStatistics() {
        super();
    }

    public TestStatistics(List<Float> scores, float rit, float rir) {
        super(scores, rit, rir);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Statistics that = (Statistics) o;
        return getStatisticsId() == that.getStatisticsId() && Float.compare(getRit(), that.getRit()) == 0 &&
                Float.compare(getRir(), that.getRir()) == 0 && Objects.equals(getScores(), that.getScores());
    }

    /**
     * Retrieves hash value of these statistics
     *
     * @return the hash value of these statistics
     */
    @Override
    public int hashCode() {
        return Objects.hash(getStatisticsId(), getScores(), getRit(), getRir());
    }
}
