package nl.tudelft.ewi.group19a.primeexambank.repositories;

import nl.tudelft.ewi.group19a.primeexambank.models.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, String> {

    @Query("SELECT c FROM Course c JOIN c.questions q WHERE q.questionId = :questionId")
    List<Course> findByQuestionId(@Param("questionId") Integer questionId);
}
