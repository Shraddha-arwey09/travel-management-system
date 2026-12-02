
package com.example.travelmanagementsystem.service;

import com.example.travelmanagementsystem.dto.RegisterRequest;
import com.example.travelmanagementsystem.dto.LoginRequest;
import com.example.travelmanagementsystem.dto.AuthResponse;

import com.example.travelmanagementsystem.entity.User;
import com.example.travelmanagementsystem.repository.UserRepository;

import com.example.travelmanagementsystem.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// Handles user registration and login
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // Constructor injection
    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // Register a new user
    public String register(RegisterRequest request) {

        // Check whether the email is already registered
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Create a new user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());

        // Encode password before saving it in MySQL
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Assign default USER role
        user.setRole("USER");

        // Save user in database
        userRepository.save(user);

        return "User registered successfully";
    }

    // Login an existing user
    public AuthResponse login(LoginRequest request) {

        // Verify email and password using Spring Security
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Generate JWT token after successful authentication
        String token = jwtService.generateToken(request.getEmail());

        // Return token to the client
        return new AuthResponse(token, "Bearer");
    }
}
