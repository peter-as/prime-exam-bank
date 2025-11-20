package nl.tudelft.ewi.group19a.primeexambank.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UserCourseId implements Serializable {
    @Column(name = "email")
    private String email;

    @Column(name = "course_Id")
    private String courseId;

    public UserCourseId() {
    }

    public UserCourseId(String email, String courseId) {
        this.email = email;
        this.courseId = courseId;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        UserCourseId that = (UserCourseId) o;
        return Objects.equals(email, that.email) && Objects.equals(courseId, that.courseId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, courseId);
    }

    @Override
    public String toString() {
        return "UserCourseId{" +
                "email='" + email + '\'' +
                ", courseId='" + courseId + '\'' +
                '}';
    }
}
