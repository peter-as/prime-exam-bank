package nl.tudelft.ewi.group19a.primeexambank.specifications;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.data.jpa.domain.Specification;

import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

/**
 * Utility class containing JPA Specifications for Exam entity filtering
 */
public class ExamSpecifications {

    private ExamSpecifications() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates a specification to filter exams accessible to a user (non-admin users only)
     *
     * @param user the user requesting access
     * @param accessibleExams list of exams the user has access to
     * @return specification for user access filtering
     */
    public static Specification<Exam> hasUserAccess(User user, List<Exam> accessibleExams) {
        if (user.isAdmin()) {
            return null; // No restriction for admin users
        }
        return (root, query, cb) -> root.in(accessibleExams);
    }

    /**
     * Creates a specification to filter exams by search text in title and associated questions
     *
     * @param search the search keyword to filter by
     * @return specification for search filtering
     */
    public static Specification<Exam> hasSearchText(String search) {
        if (search == null || search.trim().isEmpty()) {
            return null;
        }

        String searchLower = search.toLowerCase();

        // Match title
        Specification<Exam> titleSpec = (root, query, cb) ->
                cb.like(cb.lower(root.get("title")), '%' + searchLower + '%');

        // Match question content
        Specification<Exam> questionsSpec = (root, query, cb) -> {
            Subquery<Question> questionSubquery = query.subquery(Question.class);
            Root<Question> questionRoot = questionSubquery.from(Question.class);
            questionSubquery.select(questionRoot)
                    .where(cb.and(
                            cb.equal(questionRoot.get("exam"), root),
                            cb.or(
                                    cb.like(cb.lower(questionRoot.get("descriptionEN")), '%' + searchLower + '%'),
                                    cb.like(cb.lower(questionRoot.get("descriptionNL")), '%' + searchLower + '%'),
                                    cb.like(cb.lower(questionRoot.get("answerEN")), '%' + searchLower + '%'),
                                    cb.like(cb.lower(questionRoot.get("answerNL")), '%' + searchLower + '%')
                            )
                    ));

            return cb.exists(questionSubquery);
        };

        return titleSpec.or(questionsSpec);
    }

    /**
     * Creates a specification to filter exams created on or after the specified date
     *
     * @param lowerDate the minimum creation date
     * @return specification for lower date filtering
     */
    public static Specification<Exam> hasCreationDateAfter(Date lowerDate) {
        if (lowerDate == null) {
            return null;
        }

        Date startOfDay = getStartOfDay(lowerDate);
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("creationDate"), startOfDay);
    }

    /**
     * Creates a specification to filter exams created on or before the specified date
     *
     * @param upperDate the maximum creation date
     * @return specification for upper date filtering
     */
    public static Specification<Exam> hasCreationDateBefore(Date upperDate) {
        if (upperDate == null) {
            return null;
        }

        Date endOfDay = getEndOfDay(upperDate);
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("creationDate"), endOfDay);
    }

    /**
     * Creates a specification to filter exams that contain all specified tags
     *
     * @param tags array of tag names to filter by
     * @return specification for tags filtering
     */
    public static Specification<Exam> hasAllTags(String[] tags) {
        if (tags == null || tags.length == 0) {
            return null;
        }

        Specification<Exam> spec = Specification.where(null);
        for (String tagName : tags) {
            spec = spec.and((root, query, cb) -> cb.exists(query.subquery(Tag.class)
                    .select(root.join("tags"))
                    .where(cb.equal(root.join("tags").get("name"), tagName))));
        }
        return spec;
    }

    /**
     * Creates a specification to filter exams by owner name
     *
     * @param ownerName the name of the owner to filter by
     * @return specification for owner filtering
     */
    public static Specification<Exam> hasOwner(String ownerName) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            return null;
        }
        return (root, query, cb) -> cb.equal(root.get("owner").get("name"), ownerName);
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