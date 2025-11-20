package nl.tudelft.ewi.group19a.primeexambank.specifications;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.models.Statistics;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.data.jpa.domain.Specification;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/**
 * Utility class containing JPA Specifications for Question entity filtering
 */
public class QuestionSpecifications {

    private QuestionSpecifications() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates a specification to filter questions accessible to a user (non-admin users only)
     *
     * @param user the user requesting access
     * @param accessibleQuestions list of questions the user has access to
     * @return specification for user access filtering
     */
    public static Specification<Question> hasUserAccess(User user, List<Question> accessibleQuestions) {
        if (user.isAdmin()) {
            return null; // No restriction for admin users
        }
        return (root, query, cb) -> root.in(accessibleQuestions);
    }

    /**
     * Creates a specification to filter questions by search text in descriptions and answers
     *
     * @param search the search keyword to filter by
     * @return specification for search filtering
     */
    public static Specification<Question> hasSearchText(String search) {
        if (search == null || search.trim().isEmpty()) {
            return null;
        }

        String searchLower = search.toLowerCase();
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("descriptionEN")), '%' + searchLower + '%'),
                cb.like(cb.lower(root.get("descriptionNL")), '%' + searchLower + '%'),
                cb.like(cb.lower(root.get("answerEN")), '%' + searchLower + '%'),
                cb.like(cb.lower(root.get("answerNL")), '%' + searchLower + '%')
        );
    }

    /**
     * Creates a specification to filter questions created on or after the specified date
     *
     * @param lowerDate the minimum creation date
     * @return specification for lower date filtering
     */
    public static Specification<Question> hasCreationDateAfter(Date lowerDate) {
        if (lowerDate == null) {
            return null;
        }

        Date startOfDay = getStartOfDay(lowerDate);
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("creationDate"), startOfDay);
    }

    /**
     * Creates a specification to filter questions created on or before the specified date
     *
     * @param upperDate the maximum creation date
     * @return specification for upper date filtering
     */
    public static Specification<Question> hasCreationDateBefore(Date upperDate) {
        if (upperDate == null) {
            return null;
        }

        Date endOfDay = getEndOfDay(upperDate);
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("creationDate"), endOfDay);
    }

    /**
     * Creates a specification to filter questions that contain all specified tags
     *
     * @param tags array of tag names to filter by
     * @return specification for tags filtering
     */
    public static Specification<Question> hasAllTags(String[] tags) {
        if (tags == null || tags.length == 0) {
            return null;
        }

        Specification<Question> spec = Specification.where(null);
        for (String tagName : tags) {
            spec = spec.and((root, query, cb) -> cb.exists(query.subquery(Tag.class)
                    .select(root.join("tags"))
                    .where(cb.equal(root.join("tags").get("name"), tagName))));
        }
        return spec;
    }

    /**
     * Creates a specification to filter questions by owner name
     *
     * @param ownerName the name of the owner to filter by
     * @return specification for owner filtering
     */
    public static Specification<Question> hasOwner(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("owner").get("name"), ownerName);
    }

    /**
     * Creates a specification to filter questions that have statistics
     *
     * @param statisticsOnly flag to include only questions with statistics
     * @return specification for statistics filtering
     */
    public static Specification<Question> hasStatistics(String statisticsOnly) {
        if (statisticsOnly == null || !statisticsOnly.equals("true")) {
            return null;
        }
        return (root, query, cb) -> cb.isNotNull(root.get("statistics"));
    }

    /**
     * Creates a specification to filter questions with RIR greater than or equal to the specified value
     *
     * @param lowerRir the minimum RIR value
     * @return specification for lower RIR filtering
     */
    public static Specification<Question> hasRirGreaterThanOrEqual(Float lowerRir) {
        if (lowerRir == null) {
            return null;
        }
        return (root, query, cb) -> {
            // Use LEFT JOIN to safely access statistics properties, avoiding error when getting on null object
            Join<Question, Statistics> statisticsJoin = root.join("statistics", JoinType.LEFT);

            return cb.or(
                    cb.isNull(statisticsJoin),
                    cb.greaterThanOrEqualTo(statisticsJoin.get("rir"), lowerRir)
            );
        };
    }

    public static Specification<Question> hasRirLessThanOrEqual(Float upperRir) {
        if (upperRir == null) {
            return null;
        }
        return (root, query, cb) -> {
            // Use LEFT JOIN to safely access statistics properties, avoiding error when getting on null object
            Join<Question, Statistics> statisticsJoin = root.join("statistics", JoinType.LEFT);

            return cb.or(
                    cb.isNull(statisticsJoin),
                    cb.lessThanOrEqualTo(statisticsJoin.get("rir"), upperRir)
            );
        };
    }


    /**
     * Utility method to get start of day for a given date
     */
    private static Date getStartOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(TimeZone.getDefault());
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * Utility method to get end of day for a given date
     */
    private static Date getEndOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(TimeZone.getDefault());
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }
}