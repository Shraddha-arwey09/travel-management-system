package com.example.travelmanagementsystem;

import com.example.travelmanagementsystem.dto.RegisterRequest;
import com.example.travelmanagementsystem.entity.User;
import com.example.travelmanagementsystem.repository.UserRepository;
import com.example.travelmanagementsystem.security.JwtService;
import com.example.travelmanagementsystem.service.AuthService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.any;

import com.example.travelmanagementsystem.dto.LoginRequest;
import com.example.travelmanagementsystem.dto.AuthResponse;


import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    // Mock dependencies
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    // Inject mocks into AuthService
    @InjectMocks
    private AuthService authService;

    // Test 1: Register a new user successfully
    @Test
    void testRegisterUser() {

        // Create registration request
        RegisterRequest request = new RegisterRequest();
        request.setName("Rahul");
        request.setEmail("rahul@gmail.com");
        request.setPassword("Rahul@123");

        // Mock email lookup: user does not exist
        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.empty());

        // Mock password encoding
        when(passwordEncoder.encode("Rahul@123"))
                .thenReturn("encodedPassword");

        // Call registration method
        String result = authService.register(request);

        // Verify response
        assertEquals("User registered successfully", result);

        // Verify that user was saved
        verify(userRepository).save(
                org.mockito.ArgumentMatchers.any(User.class)
        );
    }
    // Test 2: Register user with an existing email
    @Test
    void testRegisterUser_DuplicateEmail() {

        // Create registration request
        RegisterRequest request = new RegisterRequest();
        request.setName("Rahul");
        request.setEmail("rahul@gmail.com");
        request.setPassword("Rahul@123");

        // Create an existing user
        User existingUser = new User();
        existingUser.setEmail("rahul@gmail.com");

        // Mock email lookup: user already exists
        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(existingUser));

        // Verify duplicate email exception
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        // Verify that no new user is saved
        verify(userRepository, never()).save(any(User.class));
    }
    // Test 3: Login successfully
    @Test
    void testLogin_Success() {

        // Create login request
        LoginRequest request = new LoginRequest();
        request.setEmail("rahul@gmail.com");
        request.setPassword("Rahul@123");

        // Mock successful authentication
        when(authenticationManager.authenticate(any(
                org.springframework.security.authentication.UsernamePasswordAuthenticationToken.class
        ))).thenReturn(null);

        // Mock JWT generation
        when(jwtService.generateToken("rahul@gmail.com"))
                .thenReturn("sample-jwt-token");

        // Call login method
        AuthResponse result = authService.login(request);

        // Verify response
        assertEquals("sample-jwt-token", result.getToken());
        assertEquals("Bearer", result.getTokenType());
    }
    // Test 4: Login with invalid credentials
    @Test
    void testLogin_InvalidCredentials() {

        // Create login request with an incorrect password
        LoginRequest request = new LoginRequest();
        request.setEmail("rahul@gmail.com");
        request.setPassword("WrongPassword");

        // Simulate Spring Security rejecting the login
        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(new BadCredentialsException("Invalid email or password"));

        // Verify that login throws an exception
        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(request)
        );

        // Verify that no JWT token is generated
        verify(jwtService, never()).generateToken(anyString());
    }

}