package nl.tudelft.ewi.group19a.primeexambank.repositories;

import nl.tudelft.ewi.group19a.primeexambank.models.UserCourseId;
import nl.tudelft.ewi.group19a.primeexambank.models.UserCoursePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCoursePermissionRepository  extends JpaRepository<UserCoursePermission, UserCourseId> {
}
