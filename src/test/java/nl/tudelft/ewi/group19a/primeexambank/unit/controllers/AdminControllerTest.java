package nl.tudelft.ewi.group19a.primeexambank.unit.controllers;

import nl.tudelft.ewi.group19a.primeexambank.controllers.AdminController;
import nl.tudelft.ewi.group19a.primeexambank.models.Course;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.AdminService;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

public class AdminControllerTest {
    AdminService adminService;
    AuthenticationService authenticationService;
    AdminController adminController;
    Model model;
    User regularUser;
    User adminUser;
    Course c1;
    Course c2;

    @BeforeEach
    void setUp() {
        adminService = Mockito.mock(AdminService.class);
        authenticationService = Mockito.mock(AuthenticationService.class);
        model = new MockModel();
        regularUser = new User("testEmail@domain.nl", "testName", false,
                List.of(), List.of(), List.of());
        adminUser = new User("admin@domain.nl", "adminName", true,
                List.of(), List.of(), List.of());
        adminController = new AdminController(adminService, authenticationService);
        c1 = new Course("testCourse1", List.of(), List.of(), List.of());
        c2 = new Course("testCourse2", List.of(), List.of(), List.of());

    }

    @Test
    void adminMainNoUser() {
        when(authenticationService.authenticateUser(null)).thenReturn(Permission.NOUSER);
        assertEquals("error_pages/not-logged-in", adminController.admin(model));
    }

    @Test
    void adminMainRestricted() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals("error_pages/no-access", adminController.admin(model));
    }

    @Test
    void adminMainValid() {
        model.addAttribute("user", adminUser);


        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.getAllCourses()).thenReturn(List.of(c1, c2));
        when(adminService.getAllUsers()).thenReturn(List.of(regularUser, adminUser));

        assertEquals("admin/admin", adminController.admin(model));
        assertEquals(adminUser, model.getAttribute("user"));
        assertEquals(List.of(c1, c2), model.getAttribute("courses"));
        assertEquals(List.of(regularUser, adminUser), model.getAttribute("allUsers"));
        assertEquals(List.of(Permission.READ, Permission.WRITE), model.getAttribute("permissions"));
    }

    @Test
    void deleteUserNoAccess() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals(HttpStatus.UNAUTHORIZED,
                adminController.deleteUser(model, "testEmail@domain.nl").getStatusCode());
    }

    @Test
    void deleteUserNotDeleted() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.deleteUserAndTakeOver("testEmail@domain.nl", adminUser)).thenReturn(false);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                adminController.deleteUser(model, "testEmail@domain.nl").getStatusCode());
    }

    @Test
    void deleteUserValid() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.deleteUserAndTakeOver("testEmail@domain.nl", adminUser)).thenReturn(true);
        assertEquals(HttpStatus.OK,
                adminController.deleteUser(model, "testEmail@domain.nl").getStatusCode());
    }

    @Test
    void removeUserFromCourseNoAccess() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals(HttpStatus.UNAUTHORIZED,
                adminController.removeUserFromCourse(model, c1.getCourseId(), regularUser.getEmail()).getStatusCode());
    }

    @Test
    void removeUserFromCourseNotRemoved() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.WRITE);
        when(adminService.removeUserFromCourse(c1.getCourseId(), regularUser.getEmail())).thenReturn(false);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                adminController.removeUserFromCourse(model, c1.getCourseId(), regularUser.getEmail()).getStatusCode());
    }

    @Test
    void removeUserFromCourseValid() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.WRITE);
        when(adminService.removeUserFromCourse(c1.getCourseId(), regularUser.getEmail())).thenReturn(true);
        assertEquals(HttpStatus.OK,
                adminController.removeUserFromCourse(model, c1.getCourseId(), regularUser.getEmail()).getStatusCode());
    }

    @Test
    void addUserNoAccess() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals(HttpStatus.UNAUTHORIZED, adminController.addUser(model, "newEmail@domain.nl",
                "newName", false).getStatusCode());
    }

    @Test
    void addUserThrowsException() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.createNewUser("newEmail@domain.nl", "newName", false))
                .thenThrow(new RuntimeException());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, adminController.addUser(model, "newEmail@domain.nl",
                "newName", false).getStatusCode());
    }

    @Test
    void addUserValid() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        User newUser = new User("newEmail@domain.nl", "newName", false,
                List.of(), List.of(), List.of());
        when(adminService.createNewUser("newEmail@domain.nl", "newName", false))
                .thenReturn(newUser);
        assertEquals(HttpStatus.OK, adminController.addUser(model, "newEmail@domain.nl",
                "newName", false).getStatusCode());
    }

    @Test
    void updateUserNoAccess() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals(HttpStatus.UNAUTHORIZED, adminController.updateUser(model, "newEmail@domain.nl",
                "newName", false).getStatusCode());
    }

    @Test
    void updateUserThrowsException() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.updateUser("newEmail@domain.nl", "newName", false))
                .thenThrow(new RuntimeException());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, adminController.updateUser(model, "newEmail@domain.nl",
                "newName", false).getStatusCode());
    }

    @Test
    void updateUserValid() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        User newUser = new User("newEmail@domain.nl", "newName", false,
                List.of(), List.of(), List.of());
        when(adminService.updateUser("newEmail@domain.nl", "newName", false))
                .thenReturn(newUser);
        assertEquals(HttpStatus.OK, adminController.updateUser(model, "newEmail@domain.nl",
                "newName", false).getStatusCode());
    }

    @Test
    void setUserPermissionNoAccess() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals(HttpStatus.UNAUTHORIZED, adminController.setUserPermission(model, regularUser.getEmail(),
                c1.getCourseId(), Permission.WRITE).getStatusCode());
    }

    @Test
    void setUserPermissionThrowsException() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.setUserPermission(regularUser.getEmail(), c1.getCourseId(), Permission.WRITE))
                .thenThrow(new RuntimeException());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, adminController.setUserPermission(model, regularUser.getEmail(),
                c1.getCourseId(), Permission.WRITE).getStatusCode());
    }

    @Test
    void setUserPermissionValid() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.setUserPermission(regularUser.getEmail(), c1.getCourseId(), Permission.WRITE))
                .thenReturn(regularUser);
        assertEquals(HttpStatus.OK, adminController.setUserPermission(model, regularUser.getEmail(),
                c1.getCourseId(), Permission.WRITE).getStatusCode());
    }

    @Test
    void createCoursePermissionNoAccess() {
        model.addAttribute("user", regularUser);
        when(authenticationService.authenticateUser(regularUser)).thenReturn(Permission.READ);
        assertEquals(HttpStatus.UNAUTHORIZED, adminController.createCourse(model, c1.getCourseId()).getStatusCode());
    }

    @Test
    void createCoursePermissionThrowsException() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.createCourse(c1.getCourseId())).thenThrow(new RuntimeException());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, adminController.createCourse(model, c1.getCourseId()).getStatusCode());

    }

    @Test
    void createCoursePermissionValid() {
        model.addAttribute("user", adminUser);
        when(authenticationService.authenticateUser(adminUser)).thenReturn(Permission.WRITE);
        when(adminService.createCourse(c1.getCourseId())).thenReturn(c1);
        assertEquals(HttpStatus.OK, adminController.createCourse(model, c1.getCourseId()).getStatusCode());

    }
}
