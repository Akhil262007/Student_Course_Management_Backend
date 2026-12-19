
package com.example.admin.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.admin.client.AuthClient;
import com.example.admin.dto.UserResponse;

import feign.FeignException;

@Service
public class AdminService {

    private final AuthClient authClient;

    public AdminService(AuthClient authClient) {
        this.authClient = authClient;
    }

    // View all students
    public List<UserResponse> getAllStudents() {
        return authClient.getAllStudents();
    }

    // View all instructors
    public List<UserResponse> getAllInstructors() {
        return authClient.getAllInstructors();
    }

    // Update student or instructor
    public UserResponse updateUser(Long id, UserResponse user) {
        return authClient.updateUser(id, user);
    }

    // Delete student or instructor
    public void deleteUser(Long id, String authorizationHeader) {
        try {
            authClient.deleteUser(id, authorizationHeader);
        } catch (FeignException e) {
            throw new ResponseStatusException(
                HttpStatus.valueOf(e.status()),
                e.contentUTF8()
            );
        }
    }
}
