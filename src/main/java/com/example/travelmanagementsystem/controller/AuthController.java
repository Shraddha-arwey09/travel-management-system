
package com.example.travelmanagementsystem.controller;

import com.example.travelmanagementsystem.dto.RegisterRequest;
import com.example.travelmanagementsystem.dto.LoginRequest;
import com.example.travelmanagementsystem.dto.AuthResponse;
import com.example.travelmanagementsystem.service.AuthService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// Handles registration and login API requests
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    // Constructor injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // API for registering a new user
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody RegisterRequest request) {

        String message = authService.register(request);

        return ResponseEntity.ok(message);
    }

    // API for logging in an existing user
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {

        AuthResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }
}
