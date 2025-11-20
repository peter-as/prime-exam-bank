package nl.tudelft.ewi.group19a.primeexambank.unit.models;

import nl.tudelft.ewi.group19a.primeexambank.models.*;

import java.util.List;
import java.util.Objects;

public class TestUser extends User {

    public TestUser() {
        super();
    }

    public TestUser(String email, String name, boolean admin,
                    List<Course> courses, List<Exam> favouriteExams, List<Question> favouriteQuestions) {
        super(email, name, admin, courses, favouriteExams, favouriteQuestions);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return isAdmin() == user.isAdmin() && Objects.equals(getEmail(), user.getEmail()) &&
                Objects.equals(getName(), user.getName()) &&
                Objects.equals(getCoursePermissions(), user.getCoursePermissions()) &&
                Objects.equals(getExams(), user.getExams()) &&
                Objects.equals(getQuestions(), user.getQuestions()) &&
                Objects.equals(getFavouriteExams(), user.getFavouriteExams()) &&
                Objects.equals(getFavouriteQuestions(), user.getFavouriteQuestions());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEmail(), getName(), isAdmin(), getCoursePermissions(), getExams(), getQuestions(),
                getFavouriteExams(), getFavouriteQuestions());
    }
}
