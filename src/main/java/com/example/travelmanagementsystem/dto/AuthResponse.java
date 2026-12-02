
package com.example.travelmanagementsystem.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthResponse {

    // JWT token generated after successful authentication
    private String token;

    // Type of authentication token
    private String tokenType;
}
