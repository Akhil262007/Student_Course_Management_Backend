package com.example.auth.service;
import com.example.auth.client.CourseClient;

import org.springframework.beans.factory.annotation.Autowired;
import java.time.Instant;
import java.util.UUID;

import com.example.auth.entity.RefreshToken;
import com.example.auth.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;

import com.example.auth.entity.User;
import com.example.auth.repository.UserRepository;
import com.example.auth.util.JwtUtil;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.auth.dto.AuthResponse;

import java.util.List;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private CourseClient courseClient;

    // Register User
    public User register(User user) {

        if (userRepository.findByUsername(user.getUsername()) != null) {
            throw new RuntimeException("Username already exists");
        }

        return userRepository.save(user);
    }

    // Login User and Generate JWT
    public AuthResponse login(String username, String password) {

        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid password");
        }

        String accessToken = jwtUtil.generateToken(
                user.getUsername(),
                user.getRole()
        );

        RefreshToken refreshToken = createRefreshToken(
                user.getUsername()
        );

        return new AuthResponse(
                accessToken,
                refreshToken.getToken()
        );
    }
    
 // Get all students
    public List<User> getAllStudents() {
        return userRepository.findByRole("STUDENT");
    }

    // Get all instructors
    public List<User> getAllInstructors() {
        return userRepository.findByRole("INSTRUCTOR");
    }
    
 // Update student or instructor by ID
    public User updateUser(Long id, User updatedUser) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + id));

        // Only STUDENT and INSTRUCTOR can be managed
        if (!existingUser.getRole().equals("STUDENT")
                && !existingUser.getRole().equals("INSTRUCTOR")) {

            throw new RuntimeException(
                    "Admin can only update students and instructors");
        }

        // Update username if provided
        if (updatedUser.getUsername() != null
                && !updatedUser.getUsername().isBlank()) {

            User userWithSameUsername =
                    userRepository.findByUsername(updatedUser.getUsername());

            // Username belongs to another user
            if (userWithSameUsername != null
                    && !userWithSameUsername.getId().equals(id)) {

                throw new RuntimeException("Username already exists");
            }

            existingUser.setUsername(updatedUser.getUsername());
        }

        // Update password if provided
        if (updatedUser.getPassword() != null
                && !updatedUser.getPassword().isBlank()) {

            existingUser.setPassword(updatedUser.getPassword());
        }

        return userRepository.save(existingUser);
    }
    
 // Delete student or instructor by ID
    public void deleteUser(Long id, String authorizationHeader) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + id));

        if (!"STUDENT".equalsIgnoreCase(user.getRole())
                && !"INSTRUCTOR".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException(
                    "Only students and instructors can be deleted");
        }

        if ("INSTRUCTOR".equalsIgnoreCase(user.getRole())) {

            Boolean hasCourses = courseClient.hasAssignedCourses(
                    id, authorizationHeader);

            if (Boolean.TRUE.equals(hasCourses)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A course exists for this instructor. First delete it or update it to another instructor ID."
                );
            }
        }

        userRepository.delete(user);
    }
    
 // Create Refresh Token
    public RefreshToken createRefreshToken(String username) {

        refreshTokenRepository.deleteByUsername(username);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUsername(username);
        refreshToken.setExpiryDate(
                Instant.now().plusSeconds(1 * 24 * 60 * 60)
        );

        return refreshTokenRepository.save(refreshToken);
    }
    
 // Generate new Access Token using Refresh Token
    public AuthResponse refreshAccessToken(String token) {

        RefreshToken refreshToken = refreshTokenRepository
                .findByToken(token)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {

            refreshTokenRepository.delete(refreshToken);

            throw new RuntimeException("Refresh token expired");
        }

        User user = userRepository.findByUsername(
                refreshToken.getUsername()
        );

        if (user == null) {
            throw new RuntimeException("User not found");
        }

        String newAccessToken = jwtUtil.generateToken(
                user.getUsername(),
                user.getRole()
        );

        return new AuthResponse(
                newAccessToken,
                refreshToken.getToken()
        );   
    }
    

public boolean isInstructor(Long instructorId) {

    return userRepository.findById(instructorId)
            .map(user -> "INSTRUCTOR".equalsIgnoreCase(user.getRole()))
            .orElse(false);
}

}