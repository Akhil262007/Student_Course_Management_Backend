package com.example.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.example.auth.dto.AuthResponse;
import org.springframework.web.bind.annotation.*;

import com.example.auth.entity.User;
import com.example.auth.service.AuthService;

import java.util.List;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    // Register
    @PostMapping("/register")
    public User register(@RequestBody User user) {
        return authService.register(user);
    }

    // Login
    @PostMapping("/login")
    public AuthResponse login(@RequestBody User user) {

        return authService.login(
                user.getUsername(),
                user.getPassword()
        );
    }
    
 // Refresh Access Token
    @PostMapping("/refresh")
    public AuthResponse refreshToken(@RequestParam String refreshToken) {

        return authService.refreshAccessToken(refreshToken);
    }
    
 // Get all students
    @GetMapping("/students")
    public List<User> getAllStudents() {
        return authService.getAllStudents();
    }

    // Get all instructors
    @GetMapping("/instructors")
    public List<User> getAllInstructors() {
        return authService.getAllInstructors();
    }
    
 // Update student or instructor by ID
    @PutMapping("/users/{id}")
    public User updateUser(
            @PathVariable Long id,
            @RequestBody User updatedUser) {

        return authService.updateUser(id, updatedUser);
    }
    
 // Delete student or instructor by ID

@DeleteMapping("/users/{id}")
public ResponseEntity<String> deleteUser(
        @PathVariable Long id,
        @RequestHeader("Authorization") String authorizationHeader) {

    authService.deleteUser(id, authorizationHeader);

    return ResponseEntity.ok("User deleted successfully");
}

    

@GetMapping("/instructors/{id}/validate")
public ResponseEntity<Boolean> validateInstructor(@PathVariable Long id) {

    boolean valid = authService.isInstructor(id);

    return ResponseEntity.ok(valid);
}

}