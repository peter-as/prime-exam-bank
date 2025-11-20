package nl.tudelft.ewi.group19a.primeexambank.models;

import jakarta.persistence.*;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.hibernate.proxy.HibernateProxy;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "user_course_permission")
public class UserCoursePermission {

    @EmbeddedId
    private UserCourseId id = new UserCourseId();

    @ManyToOne
    @MapsId("email")
    @JoinColumn(name = "email")
    private User user;

    @ManyToOne
    @MapsId("courseId")
    @JoinColumn(name = "course_Id")
    private Course course;

    @Enumerated(EnumType.STRING)
    @Column(name = "permission")
    private Permission permission;

    public UserCoursePermission() {
    }

    public UserCourseId getId() {
        return id;
    }

    public void setId(UserCourseId id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Permission getPermission() {
        return permission;
    }

    public void setPermission(Permission permission) {
        this.permission = permission;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (other == null) return false;
        Class<?> otherEffectiveClass = other instanceof HibernateProxy ? ((HibernateProxy) other).getHibernateLazyInitializer()
                .getPersistentClass() : other.getClass();
        Class<?> thisEffectiveClass = this instanceof HibernateProxy ? ((HibernateProxy) this)
                .getHibernateLazyInitializer().getPersistentClass() : this.getClass();
        if (thisEffectiveClass != otherEffectiveClass) return false;
        UserCoursePermission ucp = (UserCoursePermission) other;
        return getId() != null && Objects.equals(getId(), ucp.getId());
    }

    @Override
    public final int hashCode() {
        return this instanceof HibernateProxy
                ? ((HibernateProxy) this).getHibernateLazyInitializer().getPersistentClass().hashCode()
                : getClass().hashCode();
    }

    @Override
    public String toString() {
        return "UserCoursePermission{" +
                "id=" + id +
                ", user=" + user.getEmail() +
                ", course=" + course.getCourseId() +
                ", permission=" + permission +
                '}';
    }
}
