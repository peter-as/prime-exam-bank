package nl.tudelft.ewi.group19a.primeexambank.models;

import jakarta.persistence.*;
import org.hibernate.proxy.HibernateProxy;

import java.util.*;

@Entity
@Table(name = "statistics")
public class Statistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int statisticsId;

    @ElementCollection
    @Column(name = "scores")
    private List<Float> scores;

    @Column(name = "rit")
    private float rit;

    @Column(name = "rir")
    private float rir;

    @Column(name = "maxScore")
    private float maxScore = -1;

    protected Statistics() {}

    /**
     * Constructs a Statistics object with specified ID, values from provided CSV file, rit, and rir
     *
     * @param scores        the scores from the CSV file
     * @param rit           the rit value of the statistics
     * @param rir           the rir value of the statistics
     */
    public Statistics(List<Float> scores, float rit, float rir) {
        this.scores = scores;
        this.rit = rit;
        this.rir = rir;
    }

    public Statistics(List<Float> scores, float rit, float rir, float maxScore) {
        this.scores = scores;
        this.rit = rit;
        this.rir = rir;
        this.maxScore = maxScore;
    }

    /**
     * Retrieves the ID of the statistics
     *
     * @return the ID of the statistics
     */
    public int getStatisticsId() {
        return statisticsId;
    }


    /**
     * Retrieves a list of scores from the CSV file provided for these statistics
     *
     * @return the list of scores from the CSV file
     */
    public List<Float> getScores() {
        return scores;
    }

    /**
     * Sets a list of new scores from given CSV file
     *
     * @param csv the new CSV scores for the statistics
     */
    public void setScores(List<Float> csv) {
        this.scores = csv;
    }

    /**
     * Retrieves a rit value for these statistics
     *
     * @return the rit value
     */
    public float getRit() {
        return rit;
    }

    /**
     * Set the rit value for these statistics
     *
     * @param rit the new rit value
     */
    public void setRit(float rit) {
        this.rit = rit;
    }

    /**
     * Retrieves the rir value for these statistics
     *
     * @return the rir value
     */
    public float getRir() {
        return rir;
    }

    /**
     * Sets the rir value for these statistics
     *
     * @param rir the new rir value
     */
    public void setRir(float rir) {
        this.rir = rir;
    }

    /**
     * Sets the maximum score value for these statistics.
     * This value overrides the calculated maximum from the scores list.
     *
     * @param maxScore the maximum score value to set
     */
    public void setMaxScore(float maxScore) {
        this.maxScore = maxScore;
    }
    
    /**
     * Retrieves the maximum score from the list of scores or the maxScore field.
     * Returns -1 if the scores list is null or empty.
     *
     * @return the highest score value, or -1 if no scores exist
     */
    public float getMax() {
        if (scores == null || scores.isEmpty()) return -1;
        float max = 0;
        for (float score : scores) {
            if (score > max) {
                max = score;
            }
        }

        return max > this.maxScore ? max : this.maxScore;
    }

    /**
     * Calculates the average points achieved.
     * Returns -1 if the scores list is null or empty.
     *
     * @return the average points achieved (total points / number of scores)
     */
    public float getAveragePoints() {
        if (scores == null || scores.isEmpty()) return -1;
        float totalPoints = 0;
        for (float score : scores) {
            totalPoints += score;
        }
        return (totalPoints / scores.size());
    }


    /**
     * Calculates the fraction of average points achieved relative to maximum possible points.
     * Returns -1 if the scores list is null or empty.
     *
     * @return the ratio of average points to maximum points, or -1 if no scores exist
     */
    public float getPointsFraction() {
        if (scores == null || scores.isEmpty()) return -1;
        return getAveragePoints() / getMax();
    }
    
    /**
     * Creates an array representing the distribution of scores.
     * Each index represents a score value, and the value at that index
     * represents how many times that score appears in the scores list.
     * Returns null if the scores list is null or empty.
     *
     * @return an array containing the frequency of each score, or null if no scores exist
     */
    public int[] getPointsArray() {
        if (scores == null || scores.isEmpty()) return null;
        int[] points = new int[(int) (getMax() + 1)];
        for (Float score : scores) {
            points[score.intValue()]++;
        }
        return points;
    }

    public String getPointsArrayString() {
        int[] points = getPointsArray();
        return Arrays.toString(points);
    }

    /**
     * The equals method to determine if two objects are the same
     *
     * @param o the other object to compare to
     *
     * @return true if they're equal to one another, false otherwise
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
        Statistics statistics = (Statistics) o;
        return Objects.equals(getStatisticsId(), statistics.getStatisticsId());
    }

    /**
     * Retrieves hash value of these statistics
     *
     * @return the hash value of these statistics
     */
    @Override
    public int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    /**
     * Converts the statistics into a String format
     *
     * @return the String format of these statistics
     */
    @Override
    public String toString() {
        return "Statistics{" +
                "statisticsId=" + statisticsId +
                ", csv=" + scores +
                ", rit=" + rit +
                ", rir=" + rir +
                ", maxScore=" + maxScore +
                '}';
    }

}
