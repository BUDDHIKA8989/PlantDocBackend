package com.plantdoc.backend.controller;

import com.plantdoc.backend.model.User;
import com.plantdoc.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // GET ALL USERS
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<User> users = userService.getAllUsers();
            // Remove passwords from response
            users.forEach(user -> user.setPassword(null));

            response.put("status", "success");
            response.put("users", users);
            response.put("count", users.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to retrieve users: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(null); // Remove password
            response.put("status", "success");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.notFound().build();
        }
    }

    // GET USER BY EMAIL
    @GetMapping("/email/{email}")
    public ResponseEntity<Map<String, Object>> getUserByEmail(@PathVariable String email) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOpt = userService.getUserByEmail(email);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setPassword(null); // Remove password
            response.put("status", "success");
            response.put("user", user);
            return ResponseEntity.ok(response);
        } else {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.notFound().build();
        }
    }

    // GET USERS BY ROLE
    @GetMapping("/role/{role}")
    public ResponseEntity<Map<String, Object>> getUsersByRole(@PathVariable String role) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<User> users = userService.getUsersByRole(role);
            users.forEach(user -> user.setPassword(null));

            response.put("status", "success");
            response.put("users", users);
            response.put("count", users.size());
            response.put("role", role);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to retrieve users by role: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // CREATE NEW USER
    @PostMapping
    public ResponseEntity<Map<String, Object>> createUser(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Validate required fields
            String email = (String) request.get("email");
            String password = (String) request.get("password");
            String firstName = (String) request.get("firstName");
            String lastName = (String) request.get("lastName");
            String role = (String) request.get("role");

            if (email == null || password == null || firstName == null || lastName == null) {
                response.put("status", "error");
                response.put("message", "Required fields: email, password, firstName, lastName");
                return ResponseEntity.badRequest().body(response);
            }

            // Check if user already exists
            if (userService.getUserByEmail(email).isPresent()) {
                response.put("status", "error");
                response.put("message", "User with this email already exists");
                return ResponseEntity.badRequest().body(response);
            }

            // Create new user
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setRole(role != null ? role : "FARMER");
            user.setPhoneNumber((String) request.get("phoneNumber"));
            user.setIsActive(true);
            user.setEmailVerified(false);

            User savedUser = userService.saveUser(user);
            savedUser.setPassword(null); // Remove password from response

            response.put("status", "success");
            response.put("user", savedUser);
            response.put("message", "User created successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to create user: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // UPDATE USER
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable String id, @RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> existingUserOpt = userService.getUserById(id);
        if (existingUserOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.notFound().build();
        }

        try {
            User user = existingUserOpt.get();

            // Update fields if provided
            if (request.containsKey("firstName")) {
                user.setFirstName((String) request.get("firstName"));
            }
            if (request.containsKey("lastName")) {
                user.setLastName((String) request.get("lastName"));
            }
            if (request.containsKey("email")) {
                String newEmail = (String) request.get("email");
                // Check if email is already taken by another user
                Optional<User> emailUser = userService.getUserByEmail(newEmail);
                if (emailUser.isPresent() && !emailUser.get().getId().equals(id)) {
                    response.put("status", "error");
                    response.put("message", "Email already taken by another user");
                    return ResponseEntity.badRequest().body(response);
                }
                user.setEmail(newEmail);
            }
            if (request.containsKey("phoneNumber")) {
                user.setPhoneNumber((String) request.get("phoneNumber"));
            }
            if (request.containsKey("role")) {
                user.setRole((String) request.get("role"));
            }
            if (request.containsKey("isActive")) {
                user.setIsActive((Boolean) request.get("isActive"));
            }
            if (request.containsKey("emailVerified")) {
                user.setEmailVerified((Boolean) request.get("emailVerified"));
            }

            // Update password if provided
            if (request.containsKey("password")) {
                String newPassword = (String) request.get("password");
                if (newPassword != null && !newPassword.trim().isEmpty()) {
                    user.setPassword(passwordEncoder.encode(newPassword));
                }
            }

            user.setUpdatedAt(LocalDateTime.now());
            User updatedUser = userService.saveUser(user);
            updatedUser.setPassword(null);

            response.put("status", "success");
            response.put("user", updatedUser);
            response.put("message", "User updated successfully");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to update user: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // TOGGLE USER STATUS (ACTIVATE/DEACTIVATE)
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.notFound().build();
        }

        try {
            User user = userOpt.get();
            user.setIsActive(!user.getIsActive());
            user.setUpdatedAt(LocalDateTime.now());

            User updatedUser = userService.saveUser(user);
            updatedUser.setPassword(null);

            response.put("status", "success");
            response.put("user", updatedUser);
            response.put("message", user.getIsActive() ? "User activated" : "User deactivated");
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to toggle user status");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) {
            response.put("status", "error");
            response.put("message", "User not found");
            return ResponseEntity.notFound().build();
        }

        try {
            userService.deleteUser(id);
            response.put("status", "success");
            response.put("message", "User deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to delete user: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // GET USER STATISTICS
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<User> allUsers = userService.getAllUsers();

            long totalUsers = allUsers.size();
            long activeUsers = allUsers.stream().filter(User::getIsActive).count();
            long farmers = allUsers.stream().filter(u -> "FARMER".equals(u.getRole())).count();
            long experts = allUsers.stream().filter(u -> "EXPERT".equals(u.getRole())).count();
            long admins = allUsers.stream().filter(u -> "ADMIN".equals(u.getRole())).count();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", totalUsers);
            stats.put("activeUsers", activeUsers);
            stats.put("inactiveUsers", totalUsers - activeUsers);
            stats.put("farmers", farmers);
            stats.put("experts", experts);
            stats.put("admins", admins);

            response.put("status", "success");
            response.put("stats", stats);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Failed to get user statistics");
            return ResponseEntity.internalServerError().body(response);
        }
    }

    // SEARCH USERS
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchUsers(@RequestParam String query) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<User> allUsers = userService.getAllUsers();
            List<User> filteredUsers = allUsers.stream()
                    .filter(user ->
                            user.getFirstName().toLowerCase().contains(query.toLowerCase()) ||
                                    user.getLastName().toLowerCase().contains(query.toLowerCase()) ||
                                    user.getEmail().toLowerCase().contains(query.toLowerCase())
                    )
                    .toList();

            filteredUsers.forEach(user -> user.setPassword(null));

            response.put("status", "success");
            response.put("users", filteredUsers);
            response.put("count", filteredUsers.size());
            response.put("query", query);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Search failed: " + e.getMessage());
            return ResponseEntity.internalServerError().body(response);
        }
    }
}