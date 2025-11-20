package nl.tudelft.ewi.group19a.primeexambank.util.parser;

import nl.tudelft.ewi.group19a.primeexambank.models.Statistics;
import org.apache.commons.math3.stat.correlation.PearsonsCorrelation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/**
 * Utility class for parsing and computing statistical data from exam scores.
 * Processes raw exam score data and calculates various statistics including
 * item-total correlation (RIT) and rest-total correlation (RIR).
 */
public final class StatisticsParser {

    private static final Logger logger = LoggerFactory.getLogger(StatisticsParser.class);

    private StatisticsParser() {}
    
    /**
     * Parses a list of string arrays containing exam scores and converts them into Statistics objects.
     * The first row should contain question identifiers, and subsequent rows contain student scores.
     * An optional row containing "max_score" identifier specifies maximum scores per question.
     *
     * @param rows List of string arrays containing raw exam score data, where each array represents a row
     * @return List of Statistics objects containing processed statistical data, or null if input is null or empty
     */
    public static List<Statistics> parse(List<String[]> rows) throws Exception {
        if (rows == null || rows.isEmpty()) return null;

        logger.debug("Given input:");
        for (String[] row : rows) {
            logger.debug(Arrays.toString(row));
        }

        // Use tree map to preserve question ordering when converting to list
        Map<Integer, Float> maxScores = new TreeMap<>();
        List<List<Float>> scoresList = parseScores(rows, maxScores);

        logger.debug("Scores list: ");
        for (List<Float> scores : scoresList) {
            logger.debug(scores.toString());
        }

        logger.debug("Max scores: ");
        for (Map.Entry<Integer, Float> entry : maxScores.entrySet()) {
            logger.debug(entry.getKey() + ": " + entry.getValue());
        }

        List<Statistics> result = computeStatistics(scoresList, maxScores);
        logger.debug("Computed statistics: ");
        for (Statistics stats : result) {
            logger.debug(stats.toString());
        }

        return result;
    }

    /**
     * Converts raw score data into lists of float values grouped by question.
     *
     * @param rows List of string arrays containing raw exam score data
     * @param maxScores List of floats which will be modified to contain the max scores per question in case max_score row exists.
     * @return List of float lists where each inner list contains scores for a specific question or null for invalid input
     */
    private static List<List<Float>> parseScores(List<String[]> rows, Map<Integer, Float> maxScores) {
        // Use iterator. List implementation is singly linked-list so index-based is slow.
        Iterator<String[]> rowIterator = rows.iterator();

        // Map to store column index to question
        Map<Integer, Integer> columnQuestion = new HashMap<>();

        // Map from question to list of scores, TreeMap to ensure question order
        Map<Integer, List<Float>> questionStats = new TreeMap<>();
        
        // Define what columns belong to which question
        String[] fields = rowIterator.next();
        for (int i = 0; i < fields.length; i++) {
            String field = fields[i];
            
            // Get starting numbers from field, for instance 1b and 1c will get matched to 1. If no starting numbers, skip
            String result = Pattern.compile("^\\d+")
                    .matcher(field)
                    .results()
                    .map(MatchResult::group)
                    .findFirst()
                    .orElse(null);
            if (result == null) continue;
            int question = Integer.parseInt(result);

            if (!columnQuestion.containsValue(question)) questionStats.put(question, new ArrayList<>());
            columnQuestion.put(i, question);
        }

        logger.debug("Columns to Questions Map: ");
        for (Map.Entry<Integer, Integer> entry : columnQuestion.entrySet()) {
            logger.debug(entry.getKey() + ": " + entry.getValue());
        }

        // Iterate through student scores row by row
        int count = 0;
        while (rowIterator.hasNext()) {
            String[] row = rowIterator.next();
            boolean maxScoresRow = false;
            for (int i = 0; i < row.length; i++) {
                
                // Check if row we are in is row containing max scores
                if (row[i].equalsIgnoreCase("max_score")) {
                    maxScoresRow = true;
                    continue;
                }
                
                // Skip if column is not a (sub)question
                if (!columnQuestion.containsKey(i)) continue;

                // Get score from cell, 0 for empty/invalid input
                String scoreString = row[i];
                float score;
                try {
                    score = Float.parseFloat(scoreString);
                } catch (NumberFormatException e) {
                    score = 0f;
                }

                // Add to max scores if max scores row, else add to question scores list
                if (maxScoresRow) {
                    if (maxScores.containsKey(columnQuestion.get(i))) {
                        // Question already in map, add to total
                        maxScores.put(columnQuestion.get(i), score + maxScores.get(columnQuestion.get(i)));
                    } else {
                        // Question not yet in map
                        maxScores.put(columnQuestion.get(i), score);
                    }
                } else {
                    List<Float> scores = questionStats.get(columnQuestion.get(i));

                    // There are more scores than rows parsed, so this must be a subquestion
                    if (count < scores.size()) scores.set(count, score + scores.get(count));
                    else scores.add(score);
                }
            }
            if (!maxScoresRow) count++;
        }

        return questionStats.values().stream().toList();
    }

    /**
     * Computes statistical measures for each question based on student scores.
     * Calculates RIT (item-total correlation) and RIR (rest-total correlation)
     * using Pearson's correlation coefficient.
     *
     * @param questions List of score lists, where each inner list contains scores for one question
     * @param maxScores List of maximum possible scores for each question, can be null
     * @return List of Statistics objects containing computed statistical measures for each question
     */
    private static List<Statistics> computeStatistics(List<List<Float>> questions, Map<Integer, Float> maxScores) {
        // Conversion to list for retrieval by index, ordering ensured by use of TreeMap
        // This approach allows for discrete question numbering (e.g. an exam with questions 1 and 3 but not 2)
        List<Float> maxScoresList = new ArrayList<>(maxScores.values());
        List<Statistics> result = new ArrayList<>();
        int numQuestions = questions.size();
        int numStudents = questions.get(0).size();

        // Convert to double[][] for correlation calculation
        double[][] allData = new double[numQuestions][numStudents];
        for (int i = 0; i < numQuestions; i++) {
            for (int j = 0; j < numStudents; j++) {
                allData[i][j] = questions.get(i).get(j);
            }
        }

        // Calculate total score for each student
        double[] totals = new double[numStudents];
        for (int s = 0; s < numStudents; s++) {
            for (int i = 0; i < numQuestions; i++) {
                totals[s] += allData[i][s];
            }
        }

        // Calculate correlation with exam total for each question
        for (int q = 0; q < numQuestions; q++) {
            double[] questionScores = allData[q];

            // RIR: correlation with total excluding this question
            double[] totalExcl = new double[numStudents];
            for (int s = 0; s < numStudents; s++) {
                totalExcl[s] = totals[s] - allData[q][s];
            }

            PearsonsCorrelation corr = new PearsonsCorrelation();
            float rit;
            float rir;
            try {
                rit = (float) corr.correlation(questionScores, totals);
                rir = (float) corr.correlation(questionScores, totalExcl);
            } catch (Exception e) {
                rit = Float.NaN;
                rir = Float.NaN;
            }

            // If using map instead of list-converted map, add try catch
            // for failure when encountering discrete question numbering
            Statistics stats = maxScores.isEmpty() ?
                    new Statistics(questions.get(q), rit, rir) : new Statistics(questions.get(q), rit, rir, maxScoresList.get(q));
            result.add(stats);
        }

        return result;
    }
}

