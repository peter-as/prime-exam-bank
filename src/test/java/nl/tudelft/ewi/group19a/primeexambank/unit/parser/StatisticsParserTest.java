package nl.tudelft.ewi.group19a.primeexambank.unit.parser;

import nl.tudelft.ewi.group19a.primeexambank.util.parser.StatisticsParser;
import nl.tudelft.ewi.group19a.primeexambank.models.Statistics;
import org.apache.commons.math3.stat.correlation.PearsonsCorrelation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.ArrayList;

public class StatisticsParserTest {

    private List<String[]> createTestData() {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"1a", "1b", "2a", "2b", "extra space"});
        rows.add(new String[]{"2", "3", "1", "4", "0"}); // S1: Q1=5, Q2=5, Total=10
        rows.add(new String[]{"4", "2", "2", "3", "0"}); // S2: Q1=6, Q2=5, Total=11
        rows.add(new String[]{"1", "1", "3", "2", "0"}); // S3: Q1=2, Q2=5, Total=7
        rows.add(new String[]{"3", "3", "2", "1", "0"}); // S4: Q1=6, Q2=3, Total=9
        rows.add(new String[]{"2", "2", "4", "4", "0"}); // S5: Q1=4, Q2=8, Total=12

        return rows;
    }

    @Test
    void testParseValid() throws Exception {
        List<String[]> input = createTestData();
        List<Statistics> result = StatisticsParser.parse(input);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(5f, result.get(0).getScores().get(0));
        assertEquals(5f, result.get(1).getScores().get(0));
    }

    @Test
    void testParseEmptyOrNull() throws Exception {
        List<String[]> emptyInput = new ArrayList<>();
        List<Statistics> result = StatisticsParser.parse(emptyInput);

        assertNull(result);

        List<Statistics> result2 = StatisticsParser.parse(null);
        assertNull(result2);
    }

    @Test
    void testParseInvalidScores() throws Exception {
        List<String[]> input = new ArrayList<>();
        input.add(new String[]{"1a", "1b"});
        input.add(new String[]{"invalid", "2.0"});

        List<Statistics> result = StatisticsParser.parse(input);
        assertEquals(2f, result.get(0).getScores().get(0));
    }

    @Test
    void testStatisticalCalculations() throws Exception {
        double[] q1 = new double[]{5d, 6d, 2d, 6d, 4d};
        double[] q2 = new double[]{5d, 5d, 5d, 3d, 8d};

        double[] totals = new double[]{10d, 11d, 7d, 9d, 12d};

        PearsonsCorrelation pc = new PearsonsCorrelation();
        double rit1 = pc.correlation(q1, totals);
        double rit2 = pc.correlation(q2, totals);
        double rir1 = pc.correlation(q1, q2);
        double rir2 = pc.correlation(q2, q1);
        
        List<String[]> input = createTestData();
        List<Statistics> result = StatisticsParser.parse(input);

        float q1Rit = result.get(0).getRit();
        float q2Rit = result.get(1).getRit();
        float q1Rir = result.get(0).getRir();
        float q2Rir = result.get(1).getRir();

        assertEquals((float) rit1, q1Rit, 0.001f);
        assertEquals((float) rit2, q2Rit, 0.001f);
        assertEquals((float) rir1, q1Rir, 0.001f);
        assertEquals((float) rir2, q2Rir, 0.001f);
    }

    @Test
    void testEdgeCases() throws Exception {
        List<String[]> input = new ArrayList<>();
        input.add(new String[]{"1"});
        input.add(new String[]{"0.0"});

        List<Statistics> result = StatisticsParser.parse(input);
        assertEquals(1, result.size());
        assertEquals(0.0f, result.get(0).getScores().get(0));
        assertEquals(Float.NaN, result.get(0).getRit());
        assertEquals(Float.NaN, result.get(0).getRir());
    }

    @Test
    void testMaxScore() throws Exception {
        List<String[]> rows = new ArrayList<>();
        rows.add(new String[]{"student_name", "1a", "1b", "2a", "2b", "extra space"});
        rows.add(new String[]{"student1", "2", "3", "1", "4", "0"}); // S1: Q1=5, Q2=5, Total=10
        rows.add(new String[]{"student2", "4", "2", "2", "3", "0"}); // S2: Q1=6, Q2=5, Total=11
        rows.add(new String[]{"student3", "1", "1", "3", "2", "0"}); // S3: Q1=2, Q2=5, Total=7
        rows.add(new String[]{"student4", "3", "3", "2", "1", "0"}); // S4: Q1=6, Q2=3, Total=9
        rows.add(new String[]{"student5", "2", "2", "4", "4", "0"}); // S5: Q1=4, Q2=8, Total=12

        // Return 8 if taking max from scores list
        List<Statistics> result = StatisticsParser.parse(rows);
        assertEquals(8, result.get(1).getMax());

        rows.add(new String[]{"max_score", "4", "3", "5", "4", "0"}); // MAX: Q1=7, Q2=9

        result = StatisticsParser.parse(rows);

        // Return 9 if max score is processed correctly
        assertEquals(9, result.get(1).getMax());
    }

}
