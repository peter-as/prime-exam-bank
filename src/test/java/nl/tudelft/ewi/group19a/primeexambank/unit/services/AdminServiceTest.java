package nl.tudelft.ewi.group19a.primeexambank.unit.services;

import nl.tudelft.ewi.group19a.primeexambank.models.*;
import nl.tudelft.ewi.group19a.primeexambank.repositories.CourseRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.ExamRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.QuestionRepository;
import nl.tudelft.ewi.group19a.primeexambank.repositories.UserRepository;
import nl.tudelft.ewi.group19a.primeexambank.services.AdminService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AdminServiceTest {
    CourseRepository courseRepo;
    QuestionRepository questionRepo;
    ExamRepository examRepo;
    UserRepository userRepo;
    Course c1;
    Course c2;
    User u1;
    User u2;
    Exam exam1;
    AdminService adminService;

    @BeforeEach
    void setUp() {
        courseRepo = Mockito.mock(CourseRepository.class);
        questionRepo = Mockito.mock(QuestionRepository.class);
        examRepo = Mockito.mock(ExamRepository.class);
        userRepo = Mockito.mock(UserRepository.class);
        c1 = new Course("C1", List.of(), List.of(), List.of());
        c2 = new Course("C2", List.of(), List.of(), List.of());
        u1 = new User("u1@domain.nl", "u1Name", false, List.of(c1), List.of(), List.of());
        u2 = new User("u2@domain.nl", "u2Name", false, List.of(), List.of(), List.of());
        exam1 = new Exam(LocalDateTime.now(), LocalDateTime.now(), "Exam1", List.of());
        exam1.setOwner(u1);
        u1.setCoursePermission(c1, Permission.WRITE);
        c1.setCoursePermission(u1, Permission.WRITE);
        adminService = new AdminService(courseRepo, userRepo, questionRepo, examRepo);
    }

    @Test
    void getAllCourses() {
        when(courseRepo.findAll()).thenReturn(List.of(c1, c2));
        assertEquals(List.of(c1, c2), adminService.getAllCourses());
    }

    @Test
    void getAllUsers() {
        when(userRepo.findAll()).thenReturn(List.of(u1, u2));
        assertEquals(List.of(u1, u2), adminService.getAllUsers());
    }

    @Test
    void deleteUserAndTakeOverFalse() {
        when(userRepo.findById("abc")).thenReturn(Optional.empty());
        assertFalse(adminService.deleteUserAndTakeOver("abc", u1));
    }

    @Test
    void deleteUserAndTakeOverEmptyQuestions() {
        when(userRepo.findById(u2.getEmail())).thenReturn(Optional.of(u2));
        assertTrue(adminService.deleteUserAndTakeOver(u2.getEmail(), u1));
        verify(examRepo).saveAll(any(List.class));
        verify(questionRepo).saveAll(any(List.class));
        verify(userRepo).save(u1);
        verify(userRepo).delete(u2);
    }

    @Test
    void removeUserFromCourseFalse() {
        when(userRepo.findById("abc")).thenReturn(Optional.empty());
        when(courseRepo.findById("C1")).thenReturn(Optional.empty());
        assertFalse(adminService.removeUserFromCourse("C1", "abc"));
    }

    @Test
    void removeUserFromCourseValid() {
        when(userRepo.findById("u1")).thenReturn(Optional.of(u1));
        when(courseRepo.findById("C1")).thenReturn(Optional.of(c1));
        assertTrue(adminService.removeUserFromCourse("C1", "u1"));
        assertEquals(List.of(), u1.getCoursePermissions());
        assertEquals(List.of(), c1.getUserPermissions());
        verify(courseRepo).save(c1);
        verify(userRepo).save(u1);
    }

    @Test
    void createNewUserThrows() {
        when(userRepo.findById(u1.getEmail())).thenReturn(Optional.of(u1));
        assertThrows(RuntimeException.class, () -> {
            adminService.createNewUser(u1.getEmail(), u1.getName(), false);
        });
    }

    @Test
    void createNewUserValid() {
        when(userRepo.findById(u2.getEmail())).thenReturn(Optional.empty());
        assertEquals(u2, adminService.createNewUser(u2.getEmail(), u2.getName(), false));
        verify(userRepo).save(u2);
    }

    @Test
    void updateUserInvalid() {
        when(userRepo.findById(u2.getEmail())).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> {
            adminService.updateUser(u2.getEmail(), u2.getName(), false);
        });
    }

    @Test
    void updateUserValid() {
        when(userRepo.findById(u1.getEmail())).thenReturn(Optional.of(u1));
        assertEquals(u1, adminService.updateUser(u1.getEmail(), "u1 new", true));
        assertEquals("u1 new", u1.getName());
        assertTrue(u1.isAdmin());
        verify(userRepo).save(u1);
    }

    @Test
    void createCourseInvalid() {
        when(courseRepo.findById("ABC")).thenReturn(Optional.of(c1));
        assertThrows(RuntimeException.class, () -> {
            adminService.createCourse("ABC");
        });
    }

    @Test
    void createCourseValid() {
        when(courseRepo.findById("ABC")).thenReturn(Optional.empty());
        Course newCourse = new Course("ABC", List.of(), List.of(), List.of());
        assertEquals(newCourse, adminService.createCourse("ABC"));
        verify(courseRepo).save(newCourse);
    }

    @Test
    void setUserPermissionNoUser() {
        when(userRepo.findById("user")).thenReturn(Optional.empty());
        when(courseRepo.findById("course")).thenReturn(Optional.of(c1));
        assertThrows(RuntimeException.class, () -> {
            adminService.setUserPermission("user", "course", Permission.WRITE);
        });
    }

    @Test
    void setUserPermissionNoCourse() {
        when(userRepo.findById("user")).thenReturn(Optional.of(u1));
        when(courseRepo.findById("course")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> {
            adminService.setUserPermission("user", "course", Permission.WRITE);
        });
    }

    @Test
    void setUserPermissionValid() {
        when(userRepo.findById("user")).thenReturn(Optional.of(u2));
        when(courseRepo.findById("course")).thenReturn(Optional.of(c2));
        assertEquals(u2, adminService.setUserPermission("user", "course", Permission.WRITE));
        UserCoursePermission ucp = new UserCoursePermission();
        ucp.setPermission(Permission.WRITE);
        ucp.setCourse(c2);
        ucp.setUser(u2);
        UserCourseId userCourseId = new UserCourseId(u2.getEmail(), c2.getCourseId());
        ucp.setId(userCourseId);
        assertEquals(List.of(ucp), u2.getCoursePermissions());
        verify(courseRepo).save(c2);
        verify(userRepo).save(u2);
    }



}
