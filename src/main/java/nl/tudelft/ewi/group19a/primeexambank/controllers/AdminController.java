package nl.tudelft.ewi.group19a.primeexambank.controllers;


import nl.tudelft.ewi.group19a.primeexambank.models.Course;
import nl.tudelft.ewi.group19a.primeexambank.models.User;
import nl.tudelft.ewi.group19a.primeexambank.services.AdminService;
import nl.tudelft.ewi.group19a.primeexambank.services.AuthenticationService;
import nl.tudelft.ewi.group19a.primeexambank.services.Permission;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    AdminService adminService;
    AuthenticationService authenticationService;

    public AdminController(AdminService adminService, AuthenticationService authenticationService) {
        this.adminService = adminService;
        this.authenticationService = authenticationService;
    }

    /**
     * Primary endpoint for getting the Admin page
     *
     * @param model - Thymeleaf model
     * @return - Admin page if user is Admin
     */
    @GetMapping("")
    public String admin(Model model) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);

        if (permission == Permission.NOUSER) {
            return "error_pages/not-logged-in";
        }
        if (permission == Permission.READ || permission == Permission.RESTRICTED) { // Read only means they are not an Admin
            return "error_pages/no-access";
        }

        List<Course> courses = adminService.getAllCourses();
        List<User> users = adminService.getAllUsers();

        model.addAttribute("user", user);
        model.addAttribute("courses", courses);
        model.addAttribute("allUsers", users);
        model.addAttribute("permissions", List.of(Permission.READ, Permission.WRITE));

        return "admin/admin";
    }

    /**
     * Delete endpoint for deleting a user.
     * The exams and question that the user owned will get taken over by the admin who deleted them.
     *
     * @param model - Model used to get the active user
     * @param email - Email of user to delete
     * @return -    OK if deleted correctly,
     *              UNAUTHORIZED if active user is not Admin,
     *              Internal Server Error if something went wrong
     */
    @DeleteMapping("/delete-user/{email}")
    public ResponseEntity<?> deleteUser(Model model, @PathVariable String email) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);

        if (permission != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        boolean deleted = adminService.deleteUserAndTakeOver(email, user);
        if (deleted) {
            return ResponseEntity.status(HttpStatus.OK).body(null);
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
    }

    /**
     * Removes all permissions from a user to a course.
     *
     * @param model - Model used to get the active user
     * @param courseId - Course to remove user from
     * @param email - Email of the user to remove from course
     * @return - True if removed successfully, False otherwise
     */
    @DeleteMapping("/{courseId}/{email}")
    public ResponseEntity<?> removeUserFromCourse(Model model, @PathVariable String courseId, @PathVariable String email) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);

        if (permission != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        boolean removed = adminService.removeUserFromCourse(courseId, email);
        if (removed) {
            return ResponseEntity.status(HttpStatus.OK).build();
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

    /**
     * Endpoint used for adding a new user to the system
     *
     * @param model - Model used to get the active user
     * @param email - Email for the new user
     * @param name - Name of the new user
     * @param isAdmin - Boolean whether the user is admin or not
     * @return - OK if added successfully, UNAUTHORIZED if active user is not admin, 500 if user already exists
     */
    @PostMapping("/add-user")
    public ResponseEntity<?> addUser(Model model, @RequestParam String email, @RequestParam String name,
                          @RequestParam boolean isAdmin) {

        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);

        if (permission != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            adminService.createNewUser(email, name, isAdmin);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint used for updating a user's name and admin permissions
     *
     * @param model - Model used to get the active user
     * @param email - Email for the user to update
     * @param name - New name for the user
     * @param isAdmin - Boolean whether the user is supposed admin or not
     * @return - OK if edited successfully, UNAUTHORIZED if active user is not admin, 500 if user doesn't exist
     */
    @PostMapping("/save-user")
    public ResponseEntity<?> updateUser(Model model, @RequestParam String email, @RequestParam String name,
                                        @RequestParam boolean isAdmin) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);
        if (permission != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            adminService.updateUser(email, name, isAdmin);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint used for updating a user's permission for a given course
     *
     * @param model - Model used to get the active user
     * @param email - Email for the user to update
     * @param courseId - Course id to update the user's permissions for
     * @param newPermission - READ/WRITE permission to give
     * @return -    OK if edited successfully,
     *              UNAUTHORIZED if active user is not admin,
     *              500 if user or course doesn't exist
     */
    @PostMapping({"/save-user-permission", "/create-user-permission"})
    public ResponseEntity<?> setUserPermission(Model model, @RequestParam String email, @RequestParam String courseId,
                                        @RequestParam Permission newPermission) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);

        if (permission != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            adminService.setUserPermission(email, courseId, newPermission);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Endpoint used for creating a new course
     *
     * @param model - Model used to get the active user
     * @param courseId - Course id of the new course
     * @return - OK if added successfully, UNAUTHORIZED if active user is not admin, 500 if course already exists
     */
    @PostMapping("/add-course")
    public ResponseEntity<?> createCourse(Model model, @RequestParam String courseId) {
        User user = (User) model.getAttribute("user");
        Permission permission = authenticationService.authenticateUser(user);
        if (permission != Permission.WRITE) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        try {
            adminService.createCourse(courseId);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
