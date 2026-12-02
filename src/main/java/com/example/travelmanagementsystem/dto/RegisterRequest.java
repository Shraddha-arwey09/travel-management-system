
package com.example.travelmanagementsystem.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {

    // Name of the user registering
    private String name;

    // Email used for login
    private String email;

    // Password entered during registration
    private String password;
}
