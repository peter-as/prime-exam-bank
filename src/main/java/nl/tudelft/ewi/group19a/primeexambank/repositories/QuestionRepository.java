package nl.tudelft.ewi.group19a.primeexambank.repositories;

import nl.tudelft.ewi.group19a.primeexambank.models.Question;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Integer>, JpaSpecificationExecutor<Question> {

    @Query(
        """
        SELECT q FROM Course c
        JOIN c.questions q
        JOIN c.userPermissions ucp
        WHERE ucp.user = :user
    
        UNION
    
        SELECT q FROM Question q
        WHERE q.owner = :user
        """)
    List<Question> findAccessibleQuestionsOfUser(@Param("user") User user);
}
