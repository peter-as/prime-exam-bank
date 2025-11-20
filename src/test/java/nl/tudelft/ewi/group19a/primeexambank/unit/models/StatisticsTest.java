package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StatisticsTest {

    @Test
    public void constructorTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Statistics st2 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        assertEquals(st1, st2);

        Statistics st3 = new TestStatistics();
        Statistics st4 = new TestStatistics();
        assertEquals(st3, st4);
        assertEquals(
                "Statistics{statisticsId=0, csv=[1.24, 9.53, 1.23, 2.23], rit=0.32, rir=0.35, maxScore=-1.0}", st1.toString());
        assertEquals(0, st1.getStatisticsId());
        assertEquals(3.5575, st1.getAveragePoints(), 0.0001);
        assertEquals(0.37329486f, st1.getPointsFraction(), 0.0001f);

        Statistics st5 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Statistics st6 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        assertEquals(st5, st6);
    }

    @Test
    public void hashTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Statistics st2 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        assertEquals(st1.hashCode(), st2.hashCode());

        Statistics st3 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Statistics st4 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        assertEquals(st3.hashCode(), st4.hashCode());
    }

    @Test
    public void setterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Statistics st2 = new TestStatistics();
        st2.setScores(List.of(1.24f, 9.53f, 1.23f, 2.23f));
        st2.setRit(0.32f);
        st2.setRir(0.35f);
        assertEquals(st1, st2);
    }

    @Test
    public void getterTest() {
        Statistics st1 = new TestStatistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        Statistics st2 = new TestStatistics(st1.getScores(), st1.getRit(), st1.getRir());
        assertEquals(st1, st2);
    }

    @Test
    public void pointsArrayTest() {
        Statistics st1 = new TestStatistics(List.of(0f, 1f, 2f, 2f, 2f, 2f, 2f, 3f), 0.32f, 0.35f);
        assertArrayEquals(new int[] {1, 1, 5, 1}, st1.getPointsArray());
        assertEquals("[1, 1, 5, 1]", st1.getPointsArrayString());
    }

    @Test
    public void nullTest() {
        Statistics st1 = new TestStatistics(null, 0.32f, 0.35f);
        assertEquals(-1f, st1.getMax());
        assertEquals(-1f, st1.getAveragePoints());
        assertEquals(-1f, st1.getPointsFraction());
        assertEquals("null", st1.getPointsArrayString());
        assertNull(st1.getPointsArray());
    }

    @Test
    public void emptyTest() {
        Statistics st1 = new TestStatistics(List.of(), 0.32f, 0.35f);
        assertEquals(-1f, st1.getMax());
        assertEquals(-1f, st1.getAveragePoints());
        assertEquals(-1f, st1.getPointsFraction());
        assertEquals("null", st1.getPointsArrayString());
        assertNull(st1.getPointsArray());
    }

    @Test
    void getMax() {
        Statistics st1 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f), 0.32f, 0.35f);
        assertEquals(9.53f, st1.getMax());

        Statistics st2 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f, 2.23f), 0.32f, 0.35f, 10f);
        assertEquals(10f, st2.getMax());

        Statistics st3 = new Statistics(List.of(1.24f, 9.53f, 1.23f, 2.23f, 2.23f), 0.32f, 0.35f, 8f);
        assertEquals(9.53f, st3.getMax());
    }
}
