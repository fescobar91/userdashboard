package com.francisco.userapi.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.francisco.userapi.dto.UserRequestDTO;
import com.francisco.userapi.dto.UserResponseDTO;
import com.francisco.userapi.model.User;
import com.francisco.userapi.service.KafkaProducerService;
import com.francisco.userapi.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users (Admin)", description = "Admin operations for managing users")
public class UserManagementController {

    private final UserService userService;
    private final KafkaProducerService kafkaProducerService;

    public UserManagementController(UserService userService, KafkaProducerService kafkaProducerService) {
        this.userService = userService;
        this.kafkaProducerService = kafkaProducerService;
    }

    private UserResponseDTO convertToDTO(User user) {
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    @GetMapping
    @Operation(summary = "List users", description = "List all users (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
        List<UserResponseDTO> users = userService.getAllUsers()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by id", description = "Fetch a user by id (ADMIN, USER)")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Object> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
                .<ResponseEntity<Object>>map(user -> ResponseEntity.ok(convertToDTO(user)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found"));
    }

    @PostMapping
    @Operation(summary = "Create user", description = "Create a new user (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody UserRequestDTO newUser) {
        User user = new User();
        user.setName(newUser.getName());
        user.setEmail(newUser.getEmail());
        user.setPassword(newUser.getPassword());
        user.setRole(newUser.getRole());

        User created = userService.createUser(user);

        kafkaProducerService.sendJsonMessage("user-events",
            Map.of(
                "eventType", "USER_CREATED",
                "userId", created.getId(),
                "email", created.getEmail(),
                "role", created.getRole()
            )
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(created));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update user", description = "Update a user by id (ADMIN, USER)")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserRequestDTO updatedUser) {
        try {
            User user = new User();
            user.setName(updatedUser.getName());
            user.setEmail(updatedUser.getEmail());
            user.setPassword(updatedUser.getPassword());
            user.setRole(updatedUser.getRole());

            User updated = userService.updateUser(id, user);

            kafkaProducerService.sendJsonMessage("user-events",
                Map.of(
                    "eventType", "USER_UPDATED",
                    "userId", updated.getId(),
                    "email", updated.getEmail()
                )
            );

            return ResponseEntity.ok(convertToDTO(updated));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete user", description = "Delete a user by id (ADMIN)")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);

            kafkaProducerService.sendJsonMessage("user-events",
                Map.of(
                    "eventType", "USER_DELETED",
                    "userId", id
                )
            );

            return ResponseEntity.ok("User deleted successfully");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
