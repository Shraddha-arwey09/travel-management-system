
package com.example.travelmanagementsystem.config;

import com.example.travelmanagementsystem.security.CustomUserDetailsService;
import com.example.travelmanagementsystem.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;

@Configuration
public class SecurityConfig {

    // Encrypt passwords before storing them in the database
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Provides the authentication manager for login
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // Connects database users with Spring Security
    @Bean
    public AuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        // Loads user details from MySQL
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        // Checks passwords using BCrypt
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // Configures security rules for all API requests
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            AuthenticationProvider authenticationProvider) throws Exception {

        http
                // Disable CSRF for stateless REST APIs
                .csrf(csrf -> csrf.disable())

                // Do not create HTTP sessions
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Define public and protected API endpoints
                .authorizeHttpRequests(auth -> auth

                        // Registration and login are public
                        .requestMatchers("/api/auth/**").permitAll()

                        // Swagger documentation is publicly accessible
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // USER and ADMIN can view and search flights
                        .requestMatchers(HttpMethod.GET,
                                "/api/flights", "/api/flights/**")
                        .hasAnyRole("USER", "ADMIN")

                        // Only ADMIN can add flights
                        .requestMatchers(HttpMethod.POST, "/api/flights/**")
                        .hasRole("ADMIN")

                        // Only ADMIN can update flights
                        .requestMatchers(HttpMethod.PUT, "/api/flights/**")
                        .hasRole("ADMIN")

                        // Only ADMIN can delete flights
                        .requestMatchers(HttpMethod.DELETE, "/api/flights/**")
                        .hasRole("ADMIN")

                        // USER and ADMIN can access booking APIs
                        .requestMatchers("/api/bookings/**")
                        .hasAnyRole("USER", "ADMIN")

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )

                // Return 401 when the user is not authenticated
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.sendError(
                                    HttpServletResponse.SC_UNAUTHORIZED,
                                    "Unauthorized: Please provide a valid JWT token"
                            );
                        })
                )

                // Use our MySQL authentication provider
                .authenticationProvider(authenticationProvider)

                // Check JWT before Spring's username/password filter
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
