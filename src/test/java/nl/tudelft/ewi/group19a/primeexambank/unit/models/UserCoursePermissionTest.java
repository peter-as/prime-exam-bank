package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.Course;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.models.UserCoursePermission;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserCoursePermissionTest {

    @Test
    void testEquals() {
        UserCoursePermission permission1 = new UserCoursePermission();
        UserCoursePermission permission2 = new UserCoursePermission();
        User user = new TestUser("rich@nl.nl", "Richard TU Delft", false,
                List.of(), List.of(), List.of());
        Course course = new TestCourse("CSE2000", List.of(), List.of(), List.of());


        assertEquals(permission1, permission2); // Hibernate Equals checks only ID

        permission1.setPermission(Permission.WRITE);
        permission1.setUser(user);
        permission1.setCourse(course);
        assertEquals(user, permission1.getUser());
        assertEquals(course, permission1.getCourse());
        assertEquals(Permission.WRITE, permission1.getPermission());

    }
}