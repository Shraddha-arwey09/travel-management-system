
package com.example.travelmanagementsystem;

import com.example.travelmanagementsystem.dto.RegisterRequest;
import com.example.travelmanagementsystem.dto.LoginRequest;
import com.example.travelmanagementsystem.dto.AuthResponse;
import com.example.travelmanagementsystem.service.AuthService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "JWT_SECRET=ThisIsAValidTestSecretKeyForJwtTesting123456789"
})
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock AuthService to avoid actual database operations
    @MockitoBean
    private AuthService authService;

    // Test 1: Register a new user successfully
    @Test
    void testRegisterUser() throws Exception {

        // Mock successful registration
        when(authService.register(any(RegisterRequest.class)))
                .thenReturn("User registered successfully");

        // Prepare registration request JSON
        String registerJson = """
                {
                    "name": "Rahul",
                    "email": "rahul@gmail.com",
                    "password": "Rahul@123"
                }
                """;

        // Send POST request to registration API
        mockMvc.perform(post("/api/auth/register")
                        .contentType(APPLICATION_JSON)
                        .content(registerJson))

                // Verify HTTP 200 response
                .andExpect(status().isOk())

                // Verify registration response message
                .andExpect(content().string(
                        "User registered successfully"
                ));
    }

    // Test 2: Login successfully and receive JWT token
    @Test
    void testLoginUser() throws Exception {

        // Prepare expected authentication response
        AuthResponse authResponse =
                new AuthResponse(
                        "sample-jwt-token",
                        "Bearer"
                );

        // Mock successful login
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(authResponse);

        // Prepare login request JSON
        String loginJson = """
                {
                    "email": "rahul@gmail.com",
                    "password": "Rahul@123"
                }
                """;

        // Send POST request to login API
        mockMvc.perform(post("/api/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content(loginJson))

                // Verify HTTP 200 response
                .andExpect(status().isOk())

                // Verify JWT response
                .andExpect(jsonPath("$.token")
                        .value("sample-jwt-token"))
                .andExpect(jsonPath("$.tokenType")
                        .value("Bearer"));
    }
}
