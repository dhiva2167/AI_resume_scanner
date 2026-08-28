package com.dhivakar.resumeaudit.controller;

import com.dhivakar.resumeaudit.entity.User;
import com.dhivakar.resumeaudit.repository.UserRepository;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<User> loginOrRegister(@RequestBody LoginRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        User user = userRepository.findByEmail(request.getEmail()).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(request.getEmail());
            newUser.setName(request.getName());
            newUser.setRole(request.getRole() != null ? request.getRole() : "CANDIDATE");
            newUser.setCreatedAt(LocalDateTime.now());
            return userRepository.save(newUser);
        });

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }
        if (request.getRole() != null && !request.getRole().isBlank()) {
            user.setRole(request.getRole());
        }
        user = userRepository.save(user);

        return ResponseEntity.ok(user);
    }

    @Data
    public static class LoginRequest {
        private String email;
        private String name;
        private String role; // "HR" or "CANDIDATE"
    }
}
