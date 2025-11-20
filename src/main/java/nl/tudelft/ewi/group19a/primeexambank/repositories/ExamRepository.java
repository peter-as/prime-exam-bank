package nl.tudelft.ewi.group19a.primeexambank.repositories;

import nl.tudelft.ewi.group19a.primeexambank.models.Course;
import nl.tudelft.ewi.group19a.primeexambank.models.Exam;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExamRepository extends JpaRepository<Exam, Integer>, JpaSpecificationExecutor<Exam> {

    @Query(
        """
        SELECT DISTINCT e FROM Course c
        JOIN c.exams e
        JOIN c.userPermissions ucp
        WHERE ucp.user = :user
           OR e.owner = :user
        """)
    List<Exam> findAccessibleExamsOfUser(@Param("user") User user);

    @Query(
            "SELECT c FROM Course c JOIN Exam e ON e MEMBER OF c.exams WHERE e.examId = :examId"
    )
    Optional<Course> findCourseByExamId(int examId);
}
