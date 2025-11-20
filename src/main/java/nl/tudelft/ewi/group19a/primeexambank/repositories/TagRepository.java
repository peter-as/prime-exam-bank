package nl.tudelft.ewi.group19a.primeexambank.repositories;

import java.util.List;
import java.util.Optional;

import nl.tudelft.ewi.group19a.primeexambank.models.Tag;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface TagRepository extends JpaRepository<Tag, String> {

    @Query("SELECT DISTINCT t FROM Tag t JOIN Exam e ON t MEMBER OF e.tags JOIN Course c " +
            "ON e MEMBER OF c.exams JOIN c.userPermissions ucp WHERE ucp.user = :user")
    List<Tag> findExamTagsFromUser(@Param("user") User user);

    @Query("SELECT DISTINCT t FROM Tag t JOIN Exam e ON t MEMBER OF e.tags")
    List<Tag> findExamTags();

    @Query("SELECT DISTINCT t FROM Tag t JOIN Question q ON t MEMBER OF q.tags LEFT JOIN Course c " +
            "ON q MEMBER OF c.questions LEFT JOIN c.userPermissions ucp WHERE ucp.user = :user OR q.owner = :user")
    List<Tag> findQuestionTagsFromUser(@Param("user") User user);

    @Query("SELECT DISTINCT t FROM Tag t JOIN Question q ON t MEMBER OF q.tags")
    List<Tag> findQuestionTags();

    @Query("SELECT DISTINCT t FROM Course c JOIN c.questions q JOIN q.tags t WHERE c.courseId = :courseId")
    List<Tag> findCourseQuestionTags(@Param("courseId") String courseId);

    @Query("SELECT t FROM Tag t WHERE t.name = :name")
    Optional<Tag> findByName(@Param("name") String name);

}
