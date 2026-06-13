package com.handmadehub.auth_service.controller;

import com.handmadehub.auth_service.dto.*;
import com.handmadehub.auth_service.entity.User;
import com.handmadehub.auth_service.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserRepository userRepository;

    // GET /api/users/profile
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile retrieved",
                "user", toDTO(user)
        ));
    }

    // PUT /api/users/profile
    @PutMapping("/profile")
    public ResponseEntity<?> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileRequest req) {

        if (req.getName() != null) user.setName(req.getName());
        if (req.getEmail() != null) user.setEmail(req.getEmail());
        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Profile updated successfully",
                "user", toDTO(user)
        ));
    }

    // GET /api/users/admin/all (superadmin only)
    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllUsers(@AuthenticationPrincipal User currentUser) {
        if (currentUser.getRole() != User.Role.SUPERADMIN) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "Access denied. Super Admin privileges required"
            ));
        }

        List<Map<String, Object>> users = userRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Users retrieved successfully",
                "count", users.size(),
                "users", users
        ));
    }

    // PUT /api/users/:id/role (superadmin only)
    @PutMapping("/{id}/role")
    public ResponseEntity<?> updateUserRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest req,
            @AuthenticationPrincipal User currentUser) {

        if (currentUser.getRole() != User.Role.SUPERADMIN) {
            return ResponseEntity.status(403).body(Map.of(
                    "success", false,
                    "message", "Access denied. Super Admin privileges required"
            ));
        }

        // Prevent changing own role
        if (currentUser.getId().equals(id)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "You cannot change your own role"
            ));
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            user.setRole(User.Role.valueOf(req.getRole().toUpperCase()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "Invalid role. Must be USER, ADMIN, or SUPERADMIN"
            ));
        }

        userRepository.save(user);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "User role updated successfully",
                "user", toDTO(user)
        ));
    }

    private Map<String, Object> toDTO(User user) {
        return Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole().name(),
                "createdAt", user.getCreatedAt()
        );
    }
}