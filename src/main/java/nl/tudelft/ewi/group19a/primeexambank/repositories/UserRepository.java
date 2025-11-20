package nl.tudelft.ewi.group19a.primeexambank.repositories;

import java.util.Optional;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, String> {

    @Query("""
            SELECT DISTINCT u FROM User u
            LEFT JOIN FETCH u.coursePermissions ucp
            LEFT JOIN FETCH ucp.course c
            LEFT JOIN FETCH c.questions
            WHERE u.email = :email
        """)
    Optional<User> findByEmailWithCourseAndQuestion(@Param("email") String email);

}