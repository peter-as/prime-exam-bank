package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.UserCourseId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserCourseIdTest {

    @Test
    void testEqualsValid() {
        UserCourseId user1 = new UserCourseId("email1", "abc");
        UserCourseId user2 = new UserCourseId("email1", "abc");
        assertTrue(user1.equals(user2));
    }

    @Test
    void testEqualsNull() {
        UserCourseId user1 = new UserCourseId("email1", "abc");
        assertNotEquals(null, user1);
    }

    @Test
    void testNotEquals() {
        UserCourseId user1 = new UserCourseId("email1", "abc");
        UserCourseId user2 = new UserCourseId("email2", "abc");
        assertNotEquals(user2, user1);
    }

    @Test
    void testHashCodeValid() {
        UserCourseId user1 = new UserCourseId("email1", "abc");
        UserCourseId user2 = new UserCourseId("email1", "abc");
        assertEquals(user1.hashCode(), user2.hashCode());
    }

    @Test
    void testEmpty() {
        UserCourseId user1 = new UserCourseId();
        UserCourseId user2 = new UserCourseId();
        assertEquals(user1, user2);
    }
}